package com.jobsprout.message.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.message.vo.NotificationVO;

public interface NotificationService {
    Page<NotificationVO> getNotifications(Long userId, long pageNum, long pageSize);
    void markRead(Long userId, Long id);
    void markAllRead(Long userId);
    long getUnreadCount(Long userId);
}
