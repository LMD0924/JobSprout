package com.jobsprout.admin.vo;

import lombok.Data;

/** 企业招聘概览。 */
@Data
public class CompanyOverviewVO {

    /** 招聘中的职位数 */
    private long activeJobs;

    /** 收到的投递总数 */
    private long totalApplications;

    /** 待处理简历数 */
    private long pendingResumes;

    /** 面试数量（取消的除外） */
    private long interviewCount;

    /** 平均匹配度（%），优先按面试评分折算，无评分时按简历筛选率折算 */
    private double avgMatchScore;
}
