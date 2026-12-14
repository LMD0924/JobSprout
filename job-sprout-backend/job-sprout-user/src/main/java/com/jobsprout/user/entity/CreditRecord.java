package com.jobsprout.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** credit_record 信誉度变更与申诉记录。 */
@Data
@TableName("credit_record")
public class CreditRecord {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /** 被扣分的账号（sys_user.id）。 */
    private Long userId;
    /** user=个人信誉，company=企业信誉。 */
    private String targetType;
    private Long targetId;
    /** 正数加分 / 负数扣分。 */
    private Integer changeValue;
    private Integer balanceAfter;
    private String reason;
    /** 来源模块，如 chat-timeout。 */
    private String source;
    /** 0=无申诉 1=待审核 2=通过 3=驳回。 */
    private Integer appealStatus;
    private String appealReason;
    private String handleRemark;
    private LocalDateTime createTime;
    private LocalDateTime handleTime;
}
