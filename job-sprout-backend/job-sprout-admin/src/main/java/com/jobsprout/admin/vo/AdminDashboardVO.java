package com.jobsprout.admin.vo;

import lombok.Data;

@Data
public class AdminDashboardVO {

    private long totalUsers;

    private long totalJobs;

    private long totalCompanies;

    private long totalApplies;

    private long todayUsers;

    private long todayJobs;

    private long todayApplies;

    private long pendingJobs;

    private long pendingCompanies;

    private double userGrowthRate;

    private double jobGrowthRate;

    private double applyGrowthRate;
}
