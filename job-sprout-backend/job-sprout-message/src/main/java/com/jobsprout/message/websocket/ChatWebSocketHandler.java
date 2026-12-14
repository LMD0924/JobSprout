package com.jobsprout.message.websocket;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 聊天实时通道：按会话隔离连接，转发「正在输入」与新消息事件。
 *
 * <p>身份以网关校验后注入的 {@code X-User-Id} 请求头为准；直连时才回退到 URL 中的
 * {@code userId} 参数。前端 WebSocket 无法设置 Authorization 头，token 走 query，
 * 由网关的 AuthGlobalFilter 验证后注入身份头。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatWebSocketHandler extends TextWebSocketHandler {
    /** sessionId -> 该会话下的所有连接（同一用户可开多个标签页）。 */
    private final ConcurrentHashMap<Long, Set<WebSocketSession>> sessionConnections = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long sessionId = queryLong(session, "sessionId");
        // 网关已经校验 token 并覆盖注入 X-User-Id，优先信任请求头
        Long userId = headerLong(session, "X-User-Id");
        if (userId == null) {
            userId = queryLong(session, "userId");
        }
        if (sessionId == null || userId == null) {
            log.warn("WebSocket 握手缺少 sessionId/userId，关闭连接 {}", session.getId());
            closeQuietly(session);
            return;
        }
        session.getAttributes().put("sessionId", sessionId);
        session.getAttributes().put("userId", userId);
        sessionConnections.computeIfAbsent(sessionId, key -> ConcurrentHashMap.newKeySet()).add(session);
        log.info("WebSocket 连接建立: sessionId={}, userId={}", sessionId, userId);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        Long sessionId = (Long) session.getAttributes().get("sessionId");
        Long userId = (Long) session.getAttributes().get("userId");
        if (sessionId == null || userId == null) {
            return;
        }
        try {
            JsonNode node = objectMapper.readTree(message.getPayload());
            String type = node.path("type").asText("");
            if ("typing".equals(type)) {
                Map<String, Object> payload = new HashMap<>();
                payload.put("type", "typing");
                // 使用握手时确定的身份，避免客户端伪造 userId
                payload.put("userId", userId);
                payload.put("typing", node.path("typing").asBoolean(false));
                // 只推给同一会话的其它连接（自己的其它标签页也算「其它」）
                broadcast(sessionId, payload, session);
            } else if ("ping".equals(type)) {
                sendOne(session, Map.of("type", "pong"));
            }
        } catch (Exception e) {
            log.debug("WebSocket 消息解析失败: {}", message.getPayload(), e);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long sessionId = (Long) session.getAttributes().get("sessionId");
        if (sessionId == null) {
            return;
        }
        Set<WebSocketSession> connections = sessionConnections.get(sessionId);
        if (connections != null) {
            connections.remove(session);
            if (connections.isEmpty()) {
                sessionConnections.remove(sessionId, connections);
            }
        }
        log.info("WebSocket 连接关闭: sessionId={}, status={}", sessionId, status);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        // 传输异常后容器会触发 afterConnectionClosed，统一在那里清理
        log.debug("WebSocket 传输异常: {}", session.getId(), exception);
    }

    /**
     * 消息发送成功后，把新消息推送给该会话的所有在线连接。
     * 前端按消息 id 去重，避免同一用户多标签页重复渲染。
     */
    public void broadcastNewMessage(Long sessionId, Object messageVO) {
        if (sessionId == null || messageVO == null) {
            return;
        }
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "newMessage");
        payload.put("data", messageVO);
        broadcast(sessionId, payload, null);
    }

    private void broadcast(Long sessionId, Object payload, WebSocketSession exclude) {
        Set<WebSocketSession> connections = sessionConnections.get(sessionId);
        if (connections == null || connections.isEmpty()) {
            return;
        }
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            log.warn("WebSocket 消息序列化失败", e);
            return;
        }
        TextMessage text = new TextMessage(json);
        for (WebSocketSession target : new ArrayList<>(connections)) {
            if (target == exclude || !target.isOpen()) {
                continue;
            }
            try {
                synchronized (target) {
                    target.sendMessage(text);
                }
            } catch (IOException | RuntimeException e) {
                log.debug("WebSocket 推送失败，移除连接 {}", target.getId(), e);
                connections.remove(target);
            }
        }
    }

    private void sendOne(WebSocketSession session, Object payload) {
        if (!session.isOpen()) {
            return;
        }
        try {
            String json = objectMapper.writeValueAsString(payload);
            synchronized (session) {
                session.sendMessage(new TextMessage(json));
            }
        } catch (IOException | RuntimeException e) {
            log.debug("WebSocket 单播失败 {}", session.getId(), e);
        }
    }

    private void closeQuietly(WebSocketSession session) {
        try {
            session.close();
        } catch (IOException e) {
            log.debug("关闭 WebSocket 连接失败", e);
        }
    }

    private Long queryLong(WebSocketSession session, String name) {
        String value = queryParams(session.getUri()).get(name);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Long headerLong(WebSocketSession session, String name) {
        String value = session.getHandshakeHeaders().getFirst(name);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Map<String, String> queryParams(URI uri) {
        Map<String, String> result = new HashMap<>();
        if (uri == null || uri.getRawQuery() == null) {
            return result;
        }
        for (String pair : uri.getRawQuery().split("&")) {
            int idx = pair.indexOf('=');
            if (idx <= 0) {
                continue;
            }
            try {
                String key = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String value = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                result.put(key, value);
            } catch (IllegalArgumentException e) {
                log.debug("非法 WebSocket query 参数: {}", pair);
            }
        }
        return result;
    }
}
