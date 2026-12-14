package com.jobsprout.common.llm;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 大模型调用配置。
 *
 * <p>密钥只通过环境变量 {@code DEEPSEEK_API_KEY} 注入，仓库中不留明文。
 * 未配置密钥时 {@link #isEnabled()} 为 false，业务层会自动回落到本地规则引擎。
 */
@Data
@ConfigurationProperties(prefix = "jobsprout.llm")
public class LlmProperties {

    /** DeepSeek API Key，来自环境变量 DEEPSEEK_API_KEY。 */
    private String apiKey = "";

    /** OpenAI 兼容的基础地址。 */
    private String baseUrl = "https://api.deepseek.com";

    /** 模型 ID，DeepSeek 当前推荐 deepseek-flash。 */
    private String model = "deepseek-flash";

    /** 连接与读取超时（秒），超时即降级。 */
    private int timeoutSeconds = 20;

    /** 单次回复最大 token 数。 */
    private int maxTokens = 2500;

    /**
     * 环境变量兜底：即使 Nacos 上的旧配置覆盖了本地 yml，
     * 只要进程设置了 DEEPSEEK_API_KEY 仍然能启用大模型。
     */
    public void setApiKey(String apiKey) {
        String resolved = apiKey;
        if (resolved == null || resolved.isBlank() || resolved.startsWith("${")) {
            String fromEnv = System.getenv("DEEPSEEK_API_KEY");
            resolved = fromEnv == null ? "" : fromEnv;
        }
        this.apiKey = resolved;
    }

    public boolean isEnabled() {
        return apiKey != null && !apiKey.isBlank() && !apiKey.startsWith("${");
    }
}
