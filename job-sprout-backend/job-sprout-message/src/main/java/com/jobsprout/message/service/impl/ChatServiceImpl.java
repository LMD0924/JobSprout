package com.jobsprout.message.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.message.dto.SendMessageDTO;
import com.jobsprout.message.entity.ChatMessage;
import com.jobsprout.message.entity.ChatSession;
import com.jobsprout.message.mapper.ChatMessageMapper;
import com.jobsprout.message.mapper.ChatSessionMapper;
import com.jobsprout.message.service.ChatService;
import com.jobsprout.message.websocket.ChatWebSocketHandler;
import com.jobsprout.message.vo.ChatMessageVO;
import com.jobsprout.message.vo.ChatSessionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** 聊天业务：会话查询、消息分页及发送，所有权校验在服务层完成。 */
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {
    private final ChatSessionMapper sessionMapper;
    private final ChatMessageMapper messageMapper;
    private final ChatWebSocketHandler chatWebSocketHandler;

    @Override
    public Page<ChatSessionVO> getSessions(Long userId, long pageNum, long pageSize) {
        return sessionMapper.selectSessionPage(new Page<>(safePage(pageNum), safeSize(pageSize)), userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Page<ChatMessageVO> getMessages(Long sessionId, Long userId, long pageNum, long pageSize) {
        ChatSession session = requireOwnedSession(sessionId, userId);
        boolean isUser1 = session.getUser1Id().equals(userId);
        messageMapper.markSessionRead(sessionId, userId);
        LambdaUpdateWrapper<ChatSession> wrapper = new LambdaUpdateWrapper<ChatSession>()
                .eq(ChatSession::getId, sessionId);
        if (isUser1) {
            wrapper.set(ChatSession::getUnreadCount1, 0);
        } else {
            wrapper.set(ChatSession::getUnreadCount2, 0);
        }
        sessionMapper.update(null, wrapper);
        return messageMapper.selectMessagePage(new Page<>(safePage(pageNum), safeSize(pageSize)), sessionId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessageVO sendMessage(Long sessionId, Long userId, SendMessageDTO request) {
        ChatSession session = requireOwnedSession(sessionId, userId);
        // 已结束的会话不允许再发送消息
        if (session.getStatus() != null && session.getStatus() == 1) {
            throw new BusinessException(ResultCode.FORBIDDEN, "该会话已结束，无法发送消息");
        }
        boolean isUser1 = session.getUser1Id().equals(userId);
        Long receiverId = isUser1 ? session.getUser2Id() : session.getUser1Id();

        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setSenderId(userId);
        message.setReceiverId(receiverId);
        message.setContent(request.getContent());
        message.setType(request.getType() != null ? request.getType() : "text");
        message.setReplyTo(request.getReplyTo());
        message.setIsRead(0);
        message.setRecalled(0);
        message.setDelivered(0);
        message.setDeleted(0);
        message.setCreateTime(LocalDateTime.now());
        if (messageMapper.insert(message) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "消息发送失败");
        }
        // 本条消息已发出：对方此前发来的消息视为已送达
        messageMapper.markDelivered(sessionId, receiverId);

        LocalDateTime now = LocalDateTime.now();
        String preview = buildPreview(message.getType(), request.getContent());
        // 有人回复：等待对方回复，并重置本轮的提醒/扣分标记，重新开始计时
        LambdaUpdateWrapper<ChatSession> wrapper = new LambdaUpdateWrapper<ChatSession>()
                .eq(ChatSession::getId, sessionId)
                .set(ChatSession::getLastMessage, preview)
                .set(ChatSession::getLastMessageTime, now)
                .set(ChatSession::getPendingReplyUserId, receiverId)
                .set(ChatSession::getReplyWarned, 0)
                .set(ChatSession::getReplyPenalized, 0);
        if (isUser1) {
            wrapper.setSql("unread_count_2 = unread_count_2 + 1");
        } else {
            wrapper.setSql("unread_count_1 = unread_count_1 + 1");
        }
        sessionMapper.update(null, wrapper);

        ChatMessageVO vo = new ChatMessageVO();
        vo.setId(message.getId());
        vo.setSessionId(sessionId);
        vo.setSenderId(userId);
        vo.setContent(message.getContent());
        vo.setType(message.getType());
        vo.setIsRead(0);
        vo.setReplyTo(message.getReplyTo());
        vo.setRecalled(0);
        vo.setDelivered(0);
        vo.setCreateTime(now);
        // 发送成功后实时推送给该会话的在线连接；前端按 id 去重，未连接者由轮询兜底
        chatWebSocketHandler.broadcastNewMessage(sessionId, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recallMessage(Long messageId, Long userId) {
        ChatMessage message = messageMapper.selectById(messageId);
        if (message == null) throw new BusinessException(ResultCode.NOT_FOUND, "消息不存在");
        if (!userId.equals(message.getSenderId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能撤回自己发送的消息");
        }
        if (message.getRecalled() != null && message.getRecalled() == 1) return; // 幂等
        LocalDateTime sentAt = message.getCreateTime();
        if (sentAt == null || sentAt.isBefore(LocalDateTime.now().minusMinutes(2))) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只能撤回发送后 2 分钟内的消息");
        }
        message.setRecalled(1);
        if (messageMapper.updateById(message) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "撤回消息失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void endSession(Long sessionId, Long userId) {
        ChatSession session = requireOwnedSession(sessionId, userId);
        if (session.getStatus() != null && session.getStatus() == 1) return; // 已结束幂等
        LambdaUpdateWrapper<ChatSession> wrapper = new LambdaUpdateWrapper<ChatSession>()
                .eq(ChatSession::getId, sessionId)
                .set(ChatSession::getStatus, 1)
                .set(ChatSession::getPendingReplyUserId, null);
        sessionMapper.update(null, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reopenSession(Long sessionId, Long userId) {
        ChatSession session = requireOwnedSession(sessionId, userId);
        if (session.getStatus() == null || session.getStatus() == 0) return; // 进行中幂等
        LambdaUpdateWrapper<ChatSession> wrapper = new LambdaUpdateWrapper<ChatSession>()
                .eq(ChatSession::getId, sessionId)
                .set(ChatSession::getStatus, 0)
                .set(ChatSession::getPendingReplyUserId, null)
                .set(ChatSession::getReplyWarned, 0)
                .set(ChatSession::getReplyPenalized, 0);
        sessionMapper.update(null, wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatSessionVO getOrCreateSessionWithCompany(Long userId, Long companyId) {
        if (companyId == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "企业不存在");
        }
        Long hrUserId = sessionMapper.selectHrUserIdByCompanyId(companyId);
        if (hrUserId == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "企业不存在");
        }
        if (hrUserId.equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "不能与自己沟通");
        }

        ChatSession session = sessionMapper.selectByUserIds(userId, hrUserId);
        if (session == null) {
            session = new ChatSession();
            session.setUser1Id(userId);
            session.setUser2Id(hrUserId);
            session.setCompanyId(companyId);
            session.setStatus(0);
            session.setLastMessage("");
            session.setLastMessageTime(LocalDateTime.now());
            session.setUnreadCount1(0);
            session.setUnreadCount2(0);
            session.setCreateTime(LocalDateTime.now());
            if (sessionMapper.insert(session) != 1) {
                throw new BusinessException(ResultCode.INTERNAL_ERROR, "创建会话失败");
            }
        }

        ChatSessionVO vo = new ChatSessionVO();
        vo.setId(session.getId());
        vo.setUserId1(session.getUser1Id());
        vo.setUserId2(session.getUser2Id());
        vo.setCompanyId(session.getCompanyId());
        vo.setStatus(session.getStatus() == null ? 0 : session.getStatus());
        vo.setLastMessage(session.getLastMessage());
        vo.setLastMessageTime(session.getLastMessageTime());
        vo.setCreateTime(session.getCreateTime());
        vo.setUnreadCount(session.getUser1Id().equals(userId)
                ? session.getUnreadCount1() : session.getUnreadCount2());
        return vo;
    }

    /** 会话列表只展示简短预览，文件/语音/卡片消息不暴露 URL 或 JSON。 */
    private String buildPreview(String type, String content) {
        if ("image".equals(type)) return "[图片]";
        if ("voice".equals(type)) return "[语音]";
        if ("job-card".equals(type)) return "[职位卡片]";
        if ("resume-card".equals(type)) return "[简历卡片]";
        if ("file".equals(type)) {
            try {
                com.fasterxml.jackson.databind.JsonNode node =
                        new com.fasterxml.jackson.databind.ObjectMapper().readTree(content);
                String name = node.path("name").asText("");
                return name.isBlank() ? "[文件]" : "[文件] " + name;
            } catch (Exception e) {
                return "[文件]";
            }
        }
        if (content == null) return "";
        return content.length() > 200 ? content.substring(0, 200) : content;
    }

    private ChatSession requireOwnedSession(Long sessionId, Long userId) {
        ChatSession session = sessionMapper.selectById(sessionId);
        if (session == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "会话不存在");
        }
        if (!session.getUser1Id().equals(userId) && !session.getUser2Id().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权操作该会话");
        }
        return session;
    }

    private long safePage(long value) {
        return value < 1 ? 1 : value;
    }

    private long safeSize(long value) {
        return value < 1 ? 10 : Math.min(value, 1000);
    }
}
