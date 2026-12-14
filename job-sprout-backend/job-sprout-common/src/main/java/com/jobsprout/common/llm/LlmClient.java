package com.jobsprout.common.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 大模型客户端：封装 DeepSeek 的 OpenAI 兼容 chat/completions 接口，强制 JSON 结构化输出。
 *
 * <p>设计约定：
 * <ol>
 *   <li>{@link #isAvailable()} 为 false（未配置 key）时，调用方直接走规则引擎；</li>
 *   <li>任何网络异常、超时、空响应、JSON 解析失败都只记 warn 日志并返回 {@link Optional#empty()}，
 *       绝不把异常抛给业务链路，保证毕设演示稳定；</li>
 *   <li>日志中不输出 apiKey、请求头或完整的用户简历内容。</li>
 * </ol>
 */
@Slf4j
public class LlmClient {

    private final LlmProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public LlmClient(LlmProperties properties, ObjectMapper objectMapper, RestClient.Builder builder) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        Duration timeout = Duration.ofSeconds(Math.max(5, properties.getTimeoutSeconds()));
        factory.setConnectTimeout(timeout);
        factory.setReadTimeout(timeout);
        this.restClient = builder
                .baseUrl(properties.getBaseUrl())
                .requestFactory(factory)
                .build();
    }

    public boolean isAvailable() {
        return properties.isEnabled();
    }

    /**
     * 发起一次强制 JSON 输出的对话，并把 content 反序列化为目标类型。
     *
     * @param systemPrompt 系统提示词（必须明确要求输出 JSON）
     * @param userPrompt   用户提示词
     * @param responseType 期望的 JSON 顶层对象类型
     * @return 成功返回解析后的对象；不可用或任何失败返回 empty
     */
    public <T> Optional<T> chatJson(String systemPrompt, String userPrompt, Class<T> responseType) {
        if (!isAvailable()) return Optional.empty();

        Map<String, Object> body = Map.of(
                "model", properties.getModel(),
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                ),
                "response_format", Map.of("type", "json_object"),
                "temperature", 0.3,
                "max_tokens", Math.max(256, properties.getMaxTokens()),
                "thinking", Map.of("type", "disabled"),
                "stream", false
        );

        try {
            String response = restClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + properties.getApiKey())
                    .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);

            if (response == null || response.isBlank()) {
                log.warn("大模型返回空响应，已降级为规则引擎");
                return Optional.empty();
            }

            JsonNode root = objectMapper.readTree(response);
            String content = root.path("choices").path(0).path("message").path("content").asText("");
            if (content.isBlank()) {
                log.warn("大模型未返回有效内容（finish_reason={}），已降级为规则引擎",
                        root.path("choices").path(0).path("finish_reason").asText("unknown"));
                return Optional.empty();
            }

            T parsed = objectMapper.readValue(content, responseType);
            return Optional.ofNullable(parsed);
        } catch (Exception ex) {
            String message = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
            log.warn("大模型调用失败，已降级为规则引擎：{}", message.substring(0, Math.min(200, message.length())));
            return Optional.empty();
        }
    }
}
