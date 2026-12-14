package com.jobsprout.message.config;

import com.jobsprout.message.websocket.ChatWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * 聊天 WebSocket 配置。
 *
 * <p>握手地址：{@code /api/chat/ws}（经网关为 ws(s)://host/api/chat/ws，
 * 直连 message 服务为 ws(s)://host:8085/api/chat/ws）。Spring Cloud Gateway 默认支持
 * WebSocket 升级，网关的 {@code /api/chat/**} 路由已覆盖该路径，无需额外配置。</p>
 */
@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {
    private final ChatWebSocketHandler chatWebSocketHandler;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(chatWebSocketHandler, "/api/chat/ws")
                // 前端通常部署在其它源，放行跨域握手（身份由网关校验的 token 决定）
                .setAllowedOriginPatterns("*");
    }
}
