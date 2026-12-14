package com.jobsprout.admin.vo;

import lombok.Data;

/** 异常行为条目：同一 IP + 操作人 + 操作类型在近 1 小时内的聚合结果。 */
@Data
public class RiskItemVO {

    private String ip;

    private Long userId;

    private String operation;

    private long count;

    /** 风险等级：low / medium / high */
    private String level;
}
