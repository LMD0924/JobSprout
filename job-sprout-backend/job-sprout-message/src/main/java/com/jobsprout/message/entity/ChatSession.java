package com.jobsprout.message.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** chat_session 表实体。 */
@Data
@TableName("chat_session")
public class ChatSession {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long user1Id;
    private Long user2Id;
    private Long companyId;
    /** 会话状态：0=进行中，1=已结束。 */
    private Integer status;
    private String lastMessage;
    private LocalDateTime lastMessageTime;
    /** 当前等待回复的用户 ID（最后一条消息的接收方）。 */
    @TableField("pending_reply_user_id")
    private Long pendingReplyUserId;
    /** 当前未回复是否已触发 3 小时提醒。 */
    @TableField("reply_warned")
    private Integer replyWarned;
    /** 当前未回复是否已触发 4 小时扣分。 */
    @TableField("reply_penalized")
    private Integer replyPenalized;
    @TableField("unread_count_1")
    private Integer unreadCount1;
    @TableField("unread_count_2")
    private Integer unreadCount2;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
