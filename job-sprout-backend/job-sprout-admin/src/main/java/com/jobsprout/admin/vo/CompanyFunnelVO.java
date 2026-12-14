package com.jobsprout.admin.vo;

import lombok.Data;

/** 企业招聘漏斗：发布职位 -> 收到投递 -> 筛选 -> 面试 -> 录用。 */
@Data
public class CompanyFunnelVO {

    private long published;

    private long applications;

    private long screened;

    private long interviews;

    private long offers;
}
