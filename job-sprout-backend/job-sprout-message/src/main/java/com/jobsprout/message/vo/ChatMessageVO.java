package com.jobsprout.message.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 聊天消息展示对象。 */
@Data
public class ChatMessageVO {
    private Long id;
    private Long sessionId;
    private Long senderId;
    private String content;
    private String type;
    private Integer isRead;
    private LocalDateTime createTime;
}
