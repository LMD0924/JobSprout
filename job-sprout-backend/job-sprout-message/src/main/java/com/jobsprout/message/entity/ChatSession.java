package com.jobsprout.message.entity;

import com.baomidou.mybatisplus.annotation.IdType;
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
    private String lastMessage;
    private LocalDateTime lastMessageTime;
    private Integer unreadCount1;
    private Integer unreadCount2;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
