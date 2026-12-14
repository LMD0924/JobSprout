package com.jobsprout.message.scheduler;

import com.jobsprout.message.service.ChatLifecycleService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 聊天超时定时检测：每 5 分钟扫描一次未回复会话。
 */
@Component
@RequiredArgsConstructor
public class ChatTimeoutScheduler {
    private static final Logger log = LoggerFactory.getLogger(ChatTimeoutScheduler.class);
    private final ChatLifecycleService lifecycleService;

    @Scheduled(fixedDelay = 5 * 60 * 1000L, initialDelay = 30 * 1000L)
    public void run() {
        log.debug("执行聊天超时检测...");
        lifecycleService.checkTimeout();
    }
}
