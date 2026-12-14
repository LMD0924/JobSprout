package com.jobsprout.admin.vo;

import lombok.Data;

/** 个人求职概览。 */
@Data
public class MyOverviewVO {

    /** 累计投递数 */
    private long totalApplied;

    /** 面试数量 */
    private long interviews;

    /** 收藏职位数 */
    private long favorites;

    /** 录用（Offer）数量 */
    private long offers;

    /** 待处理投递数 */
    private long pendingCount;

    /** 企业响应率（%），0-100 */
    private double responseRate;

    /** 平均响应天数 */
    private double avgResponseDays;
}
