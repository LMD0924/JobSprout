package com.jobsprout.job.vo;

import lombok.Data;

import java.util.List;

/** 企业工作台统计数据。 */
@Data
public class CompanyDashboardVO {
    private Long totalJobs;
    private Long activeJobs;
    private Long totalApplies;
    private Long pendingApplies;
    private Long todayApplies;
    private List<CompanyApplyVO> recentApplications;
    private List<InterviewVO> upcomingInterviews;
}
