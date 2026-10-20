package com.jobsprout.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminChatMessageVO {

    private Long id;

    private Long sessionId;

    private Long senderId;

    private String content;

    private String type;

    private Integer isRead;

    private LocalDateTime createTime;

    private String senderName;
}
