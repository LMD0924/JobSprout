package com.jobsprout.gateway.filter;

import com.jobsprout.common.config.JwtProperties;
import com.jobsprout.common.util.JwtUtil;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 网关 JWT 鉴权过滤器：白名单直接放行，其他请求校验 token 后把用户信息传给下游。
 */
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {
    private static final Set<String> WHITE_LIST = Set.of(
            "/api/auth/login", "/api/auth/register", "/doc.html"
    );
    /** 公开的只读职位接口（首页展示用），仅 GET/HEAD 放行。 */
    private static final Set<String> PUBLIC_GET = Set.of(
            "/api/jobs", "/api/jobs/recommend"
    );
    private static final Pattern PUBLIC_JOB_DETAIL = Pattern.compile("/api/jobs/\\d+");
    /** 聊天 WebSocket 握手路径（子路径预留），与 message 模块注册的路径一致。 */
    private static final String WS_CHAT_PATH = "/api/chat/ws";
    private final JwtUtil jwtUtil;
    private final JwtProperties jwtProperties;

    public AuthGlobalFilter(JwtUtil jwtUtil, JwtProperties jwtProperties) {
        this.jwtUtil = jwtUtil;
        this.jwtProperties = jwtProperties;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        String method = exchange.getRequest().getMethod().name();
        boolean readOnly = "GET".equals(method) || "HEAD".equals(method);
        boolean publicImage = readOnly && path.matches("/api/user/files/images/[a-f0-9]{32}\\.(jpg|png)");
        boolean publicJob = readOnly && (PUBLIC_GET.contains(path) || PUBLIC_JOB_DETAIL.matcher(path).matches());
        if (publicImage || publicJob || isWhiteListed(path) || "OPTIONS".equalsIgnoreCase(method)) {
            return chain.filter(exchange);
        }
        String authorization = exchange.getRequest().getHeaders().getFirst(jwtProperties.getHeader());
        String prefix = jwtProperties.getPrefix() == null ? "Bearer " : jwtProperties.getPrefix();
        String token = authorization == null ? "" : authorization.startsWith(prefix)
                ? authorization.substring(prefix.length()).trim() : authorization.trim();
        // 浏览器 WebSocket 不能自定义 Authorization 头，聊天握手改为从 query 读 token
        if (token.isEmpty() && isWsChatPath(path)) {
            String queryToken = exchange.getRequest().getQueryParams().getFirst("token");
            if (queryToken != null && !queryToken.isBlank()) {
                token = queryToken.trim();
            }
        }
        if (!jwtUtil.validateToken(token)) return unauthorized(exchange);
        final String validatedToken = token;
        try {
            ServerWebExchange forwarded = exchange.mutate().request(request -> request.headers(headers -> {
                headers.remove("X-User-Id");
                headers.remove("X-Username");
                headers.remove("X-Role");
                headers.remove("X-Client-IP");
                if (exchange.getRequest().getRemoteAddress() != null) {
                    headers.set("X-Client-IP", exchange.getRequest().getRemoteAddress().getAddress().getHostAddress());
                }
                headers.add("X-User-Id", String.valueOf(jwtUtil.getUserId(validatedToken)));
                headers.add("X-Username", jwtUtil.getUsername(validatedToken));
                headers.add("X-Role", jwtUtil.getRole(validatedToken));
            })).build();
            return chain.filter(forwarded);
        } catch (RuntimeException ex) {
            return unauthorized(exchange);
        }
    }

    private boolean isWhiteListed(String path) {
        return WHITE_LIST.contains(path) || path.startsWith("/webjars/")
                || "/v3/api-docs".equals(path) || path.startsWith("/v3/api-docs/");
    }

    private boolean isWsChatPath(String path) {
        return WS_CHAT_PATH.equals(path) || path.startsWith(WS_CHAT_PATH + "/");
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body = "{\"code\":401,\"message\":\"未登录或登录已过期\",\"data\":null}".getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(body);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
