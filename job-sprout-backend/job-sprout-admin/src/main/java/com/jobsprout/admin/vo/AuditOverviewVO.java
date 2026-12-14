package com.jobsprout.admin.vo;

import lombok.Data;

/** 审计风控概览。 */
@Data
public class AuditOverviewVO {

    /** 今日操作总数 */
    private long todayOperations;

    /** 今日失败操作数 */
    private long failedOperations;

    /** 今日活跃操作人数 */
    private long activeUsers;

    /** 今日可疑 IP 数量（高频操作或多次失败） */
    private long suspiciousIps;
}
