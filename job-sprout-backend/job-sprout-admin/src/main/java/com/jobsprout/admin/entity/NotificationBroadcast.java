package com.jobsprout.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告群发记录（一次群发对应一条记录）。
 * 每个接收用户的具体通知仍落在 notification 表，通过 broadcast_id 关联。
 */
@Data
@TableName("notification_broadcast")
public class NotificationBroadcast {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String content;

    /** announce / activity / system */
    private String type;

    /** all / student / company */
    private String audience;

    /** 实际覆盖人数 */
    private Integer targetCount;

    /** 发布管理员 id */
    private Long senderId;

    /** 1=已发送 0=已撤回 */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;
}