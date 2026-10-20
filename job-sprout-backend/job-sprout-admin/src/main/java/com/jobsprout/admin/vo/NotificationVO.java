package com.jobsprout.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员视角的公告记录（一条群发公告一行）。
 */
@Data
public class NotificationVO {

    private Long id;

    private String title;

    private String content;

    /** announce / activity / system */
    private String type;

    /** all / student / company */
    private String audience;

    /** 实际覆盖人数 */
    private Integer targetCount;

    /** 1=已发送 0=已撤回 */
    private Integer status;

    private LocalDateTime createTime;
}