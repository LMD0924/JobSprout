package com.jobsprout.message.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.message.service.NotificationService;
import com.jobsprout.message.vo.NotificationVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 系统通知接口，身份由 Gateway 注入的 X-User-Id 请求头提供。 */
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    public Result<Page<NotificationVO>> list(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(notificationService.getNotifications(requireUserId(userId), pageNum, pageSize));
    }

    @PatchMapping("/{id}/read")
    public Result<Void> markRead(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable Long id) {
        notificationService.markRead(requireUserId(userId), id);
        return Result.success();
    }

    @PatchMapping("/read-all")
    public Result<Void> markAllRead(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        notificationService.markAllRead(requireUserId(userId));
        return Result.success();
    }

    @GetMapping("/unread-count")
    public Result<Long> unreadCount(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(notificationService.getUnreadCount(requireUserId(userId)));
    }

    private Long requireUserId(String value) {
        try {
            if (value == null || value.isBlank()) throw new NumberFormatException();
            return Long.valueOf(value);
        } catch (NumberFormatException ex) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
    }
}
