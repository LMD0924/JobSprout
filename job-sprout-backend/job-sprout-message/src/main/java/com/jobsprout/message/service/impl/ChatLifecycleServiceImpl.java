package com.jobsprout.message.service.impl;

import com.jobsprout.message.mapper.ChatLifecycleMapper;
import com.jobsprout.message.service.ChatLifecycleService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 聊天超时处理：
 * - 超过 3 小时未回复：给待回复方发系统消息提醒（每轮仅一次）。
 * - 超过 4 小时未回复：扣待回复方信誉度（每轮仅一次），企业账号扣 company_info，普通用户扣 sys_user。
 * "每轮"以有人发送新消息为界，发送时会重置提醒/扣分标记。
 */
@Service
@RequiredArgsConstructor
public class ChatLifecycleServiceImpl implements ChatLifecycleService {
    private static final Logger log = LoggerFactory.getLogger(ChatLifecycleServiceImpl.class);

    /** 超时阈值（小时）。 */
    private static final int WARN_HOURS = 3;
    private static final int PENALTY_HOURS = 4;
    /** 每次超时扣分值。 */
    private static final int PENALTY_SCORE = 5;

    private final ChatLifecycleMapper lifecycleMapper;

    @Override
    public void checkTimeout() {
        try {
            checkWarn();
            checkPenalty();
        } catch (Exception e) {
            log.error("聊天超时检测异常", e);
        }
    }

    /** 3 小时未回复 → 系统消息提醒。 */
    private void checkWarn() {
        LocalDateTime before = LocalDateTime.now().minusHours(WARN_HOURS);
        List<Map<String, Object>> rows = lifecycleMapper.findPendingReplySessions(before, 0);
        for (Map<String, Object> row : rows) {
            Long sessionId = num(row.get("sessionId"));
            Long pendingUserId = num(row.get("pendingUserId"));
            if (sessionId == null || pendingUserId == null) continue;
            // 先抢占标记，保证幂等（并发/重复执行只提醒一次）
            if (lifecycleMapper.markWarned(sessionId) == 0) continue;
            try {
                lifecycleMapper.insertNotification(
                        pendingUserId,
                        "沟通回复提醒",
                        "你有一条沟通消息已超过 " + WARN_HOURS + " 小时未回复，请及时回复；超过 "
                                + PENALTY_HOURS + " 小时未回复将影响你的信誉度。",
                        "system",
                        "/chat");
            } catch (Exception e) {
                log.warn("写入超时提醒通知失败 sessionId={}, userId={}", sessionId, pendingUserId, e);
            }
        }
    }

    /** 4 小时未回复 → 扣信誉度，并发通知。 */
    private void checkPenalty() {
        LocalDateTime before = LocalDateTime.now().minusHours(PENALTY_HOURS);
        List<Map<String, Object>> rows = lifecycleMapper.findPendingReplySessions(before, 1);
        for (Map<String, Object> row : rows) {
            Long sessionId = num(row.get("sessionId"));
            Long pendingUserId = num(row.get("pendingUserId"));
            if (sessionId == null || pendingUserId == null) continue;
            // 先抢占扣分标记，保证每轮只扣一次
            if (lifecycleMapper.markPenalized(sessionId) == 0) continue;
            try {
                String role = str(row.get("pendingRole"));
                boolean isCompany = "COMPANY".equalsIgnoreCase(role);
                if (isCompany) {
                    lifecycleMapper.deductCompanyCredit(pendingUserId, PENALTY_SCORE);
                } else {
                    lifecycleMapper.deductUserCredit(pendingUserId, PENALTY_SCORE);
                }
                // 补写信誉度变更记录，供用户查询与申诉
                Long beforeScore = num(row.get("creditScore"));
                int balanceAfter = Math.max(0, (beforeScore == null ? 100 : beforeScore.intValue()) - PENALTY_SCORE);
                lifecycleMapper.insertCreditRecord(pendingUserId, isCompany ? "company" : "user",
                        pendingUserId, -PENALTY_SCORE, balanceAfter,
                        "超过" + PENALTY_HOURS + "小时未回复消息", "chat-timeout");
                lifecycleMapper.insertNotification(
                        pendingUserId,
                        "信誉度变更提醒",
                        "因沟通消息超过 " + PENALTY_HOURS + " 小时未回复，你的信誉度已扣减 " + PENALTY_SCORE
                                + " 分。及时回复可维护良好的平台信誉。",
                        "system",
                        "/chat");
            } catch (Exception e) {
                log.warn("超时扣分处理失败 sessionId={}, userId={}", sessionId, pendingUserId, e);
            }
        }
    }

    private static Long num(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.longValue();
        try { return Long.valueOf(v.toString()); } catch (Exception e) { return null; }
    }

    private static String str(Object v) {
        return v == null ? null : v.toString();
    }
}
