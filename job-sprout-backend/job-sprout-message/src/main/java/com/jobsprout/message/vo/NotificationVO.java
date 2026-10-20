package com.jobsprout.message.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 系统通知展示对象。 */
@Data
public class NotificationVO {
    private Long id;
    private Long userId;
    private String title;
    private String content;
    private String type;
    private String link;
    private Integer isRead;
    private LocalDateTime createTime;
}
