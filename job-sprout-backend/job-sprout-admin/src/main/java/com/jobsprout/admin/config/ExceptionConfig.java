package com.jobsprout.admin.config;

import com.jobsprout.common.exception.GlobalExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/** 显式导入公共异常处理器，业务包扫描不会自动覆盖 common 包。 */
@Configuration
@Import(GlobalExceptionHandler.class)
public class ExceptionConfig { }
