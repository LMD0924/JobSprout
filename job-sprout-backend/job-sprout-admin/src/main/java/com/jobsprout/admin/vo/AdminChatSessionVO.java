package com.jobsprout.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminChatSessionVO {

    private Long id;

    private Long user1Id;

    private Long user2Id;

    private String lastMessage;

    private LocalDateTime lastMessageTime;

    private LocalDateTime createTime;

    private String user1Name;

    private String user2Name;
    private String user1Role;
    private String user2Role;
    private Long companyId;
    private String companyName;
    private Long messageCount;
}
