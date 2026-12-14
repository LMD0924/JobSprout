package com.jobsprout.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 信誉度变更记录展示对象。 */
@Data
public class CreditRecordVO {
    private Long id;
    private Long userId;
    private String targetType;
    private Long targetId;
    private Integer changeValue;
    private Integer balanceAfter;
    private String reason;
    private String source;
    /** 0=无申诉 1=待审核 2=通过 3=驳回。 */
    private Integer appealStatus;
    private String appealReason;
    private String handleRemark;
    private LocalDateTime createTime;
    private LocalDateTime handleTime;
}
