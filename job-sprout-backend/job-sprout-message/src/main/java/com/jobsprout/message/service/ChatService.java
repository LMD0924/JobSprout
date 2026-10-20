package com.jobsprout.message.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.message.dto.SendMessageDTO;
import com.jobsprout.message.vo.ChatMessageVO;
import com.jobsprout.message.vo.ChatSessionVO;

public interface ChatService {
    Page<ChatSessionVO> getSessions(Long userId, long pageNum, long pageSize);
    Page<ChatMessageVO> getMessages(Long sessionId, Long userId, long pageNum, long pageSize);
    ChatMessageVO sendMessage(Long sessionId, Long userId, SendMessageDTO request);
}
