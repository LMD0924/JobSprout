package com.jobsprout.common.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobsprout.common.llm.LlmClient;
import com.jobsprout.common.llm.LlmProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

/** 自动装配大模型客户端，各业务模块无需重复配置。 */
@AutoConfiguration
@EnableConfigurationProperties(LlmProperties.class)
public class LlmAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LlmClient llmClient(LlmProperties properties,
                               ObjectMapper objectMapper,
                               RestClient.Builder restClientBuilder) {
        return new LlmClient(properties, objectMapper, restClientBuilder);
    }
}
