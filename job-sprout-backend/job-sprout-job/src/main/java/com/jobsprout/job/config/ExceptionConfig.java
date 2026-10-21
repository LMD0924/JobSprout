package com.jobsprout.job.config;

import com.jobsprout.common.exception.GlobalExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/** 将校验和业务异常转换为前端可读取的统一返回。 */
@Configuration
@Import(GlobalExceptionHandler.class)
public class ExceptionConfig { }
