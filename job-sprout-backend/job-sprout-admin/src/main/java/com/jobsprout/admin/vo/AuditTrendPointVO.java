package com.jobsprout.admin.vo;

import lombok.Data;

/** 审计操作量按天趋势点。 */
@Data
public class AuditTrendPointVO {

    private String date;

    private long total;

    private long failed;
}
