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
        boolean isUser1 = session.getUser1Id().equals(userId);
        Long receiverId = isUser1 ? session.getUser2Id() : session.getUser1Id();

        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setSenderId(userId);
        message.setReceiverId(receiverId);
        message.setContent(request.getContent());
        message.setType(request.getType() != null ? request.getType() : "text");
        message.setIsRead(0);
        message.setDeleted(0);
        message.setCreateTime(LocalDateTime.now());
        if (messageMapper.insert(message) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "消息发送失败");
        }

        LocalDateTime now = LocalDateTime.now();
        LambdaUpdateWrapper<ChatSession> wrapper = new LambdaUpdateWrapper<ChatSession>()
                .eq(ChatSession::getId, sessionId)
                .set(ChatSession::getLastMessage, request.getContent())
                .set(ChatSession::getLastMessageTime, now);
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
        vo.setCreateTime(now);
        return vo;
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
