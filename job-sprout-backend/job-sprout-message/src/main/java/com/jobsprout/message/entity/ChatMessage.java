package com.jobsprout.message.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** chat_message 表实体。 */
@Data
@TableName("chat_message")
public class ChatMessage {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long sessionId;
    private Long senderId;
    private Long receiverId;
    private String content;
    private String type;
    private Integer isRead;
    /** 引用的消息ID（回复某条消息时填写）。 */
    private Long replyTo;
    /** 是否已撤回 0否 1是；撤回后 content 保留，由前端展示「消息已撤回」。 */
    private Integer recalled;
    /** 是否已送达对方 0否 1是。 */
    private Integer delivered;
    private LocalDateTime createTime;
    @TableLogic
    private Integer deleted;
}
