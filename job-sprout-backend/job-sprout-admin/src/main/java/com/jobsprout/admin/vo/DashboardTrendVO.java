package com.jobsprout.admin.vo;

import lombok.Data;

import java.util.List;

@Data
public class DashboardTrendVO {

    private List<String> dates;

    private List<Long> users;

    private List<Long> jobs;

    private List<Long> applies;
}
