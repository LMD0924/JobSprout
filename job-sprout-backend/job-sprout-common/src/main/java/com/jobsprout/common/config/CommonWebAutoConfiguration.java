package com.jobsprout.common.config;

import com.jobsprout.common.exception.GlobalExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

/**
 * 公共 Web 能力自动装配。
 *
 * <p>背景：各业务模块的启动类默认只扫描自身包（如 com.jobsprout.resume），
 * 不会扫描 com.jobsprout.common，导致 {@link GlobalExceptionHandler} 在
 * resume/interview/job/admin/message/user 等模块中不生效，业务异常会以
 * Tomcat 默认错误页（HTTP 500）暴露出去，前端拿不到 code 与提示语。
 *
 * <p>这里通过自动装配统一注册；已自行扫描到该 Bean 的模块（auth、gateway）
 * 由 {@code @ConditionalOnMissingBean} 自动跳过，不会产生重复定义。
 * 网关是 WebFlux 应用，异常处理链路不同，故限定 SERVLET 环境。
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class CommonWebAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }
}
