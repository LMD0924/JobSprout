package com.jobsprout.message.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 聊天会话展示对象，附带对方用户昵称和头像。 */
@Data
public class ChatSessionVO {
    private Long id;
    private Long userId1;
    private Long userId2;
    private Long companyId;
    private String lastMessage;
    private LocalDateTime lastMessageTime;
    private Integer unreadCount;
    private String otherUserName;
    private String otherUserAvatar;
    private LocalDateTime createTime;
}
