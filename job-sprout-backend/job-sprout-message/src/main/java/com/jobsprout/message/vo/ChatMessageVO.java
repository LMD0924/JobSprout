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
    /** 引用的消息ID；前端可按此 id 找原文展示引用摘要。 */
    private Long replyTo;
    /** 是否已撤回 0否 1是。 */
    private Integer recalled;
    /** 是否已送达 0否 1是。 */
    private Integer delivered;
    private LocalDateTime createTime;
}
