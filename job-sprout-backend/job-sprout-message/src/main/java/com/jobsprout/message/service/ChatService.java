package com.jobsprout.message.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.message.dto.SendMessageDTO;
import com.jobsprout.message.vo.ChatMessageVO;
import com.jobsprout.message.vo.ChatSessionVO;

public interface ChatService {
    Page<ChatSessionVO> getSessions(Long userId, long pageNum, long pageSize);
    Page<ChatMessageVO> getMessages(Long sessionId, Long userId, long pageNum, long pageSize);
    ChatMessageVO sendMessage(Long sessionId, Long userId, SendMessageDTO request);

    /** 撤回自己发送的消息，仅限发送后 2 分钟内。 */
    void recallMessage(Long messageId, Long userId);

    /** 结束会话；结束后双方均不能再发送消息。 */
    void endSession(Long sessionId, Long userId);

    /** 重新开启已结束的会话。 */
    void reopenSession(Long sessionId, Long userId);

    /** 与指定企业建立（或复用）会话，返回会话 VO。 */
    ChatSessionVO getOrCreateSessionWithCompany(Long userId, Long companyId);
}
