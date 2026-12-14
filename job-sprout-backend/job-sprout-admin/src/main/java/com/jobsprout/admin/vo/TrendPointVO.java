package com.jobsprout.admin.vo;

import lombok.Data;

/** 按天聚合的趋势点（日期 + 数量）。 */
@Data
public class TrendPointVO {

    private String date;

    private long count;
}
