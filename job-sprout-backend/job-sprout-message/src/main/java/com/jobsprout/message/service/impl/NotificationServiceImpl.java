package com.jobsprout.message.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.message.mapper.NotificationMapper;
import com.jobsprout.message.service.NotificationService;
import com.jobsprout.message.vo.NotificationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 系统通知业务：通知查询、标记已读及未读计数。 */
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final NotificationMapper notificationMapper;

    @Override
    public Page<NotificationVO> getNotifications(Long userId, long pageNum, long pageSize) {
        return notificationMapper.selectNotificationPage(new Page<>(safePage(pageNum), safeSize(pageSize)), userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markRead(Long userId, Long id) {
        if (notificationMapper.markRead(userId, id) == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "通知不存在或已读");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllRead(Long userId) {
        notificationMapper.markAllRead(userId);
    }

    @Override
    public long getUnreadCount(Long userId) {
        return notificationMapper.countUnread(userId);
    }

    private long safePage(long value) {
        return value < 1 ? 1 : value;
    }

    private long safeSize(long value) {
        return value < 1 ? 10 : Math.min(value, 1000);
    }
}
