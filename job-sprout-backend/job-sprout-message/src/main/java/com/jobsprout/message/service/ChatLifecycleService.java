package com.jobsprout.message.service;

/**
 * 聊天生命周期定时任务：检测超时未回复，触发提醒与信誉度扣分。
 */
public interface ChatLifecycleService {
    /** 执行一次超时检测（供定时任务与手动触发调用）。 */
    void checkTimeout();
}
