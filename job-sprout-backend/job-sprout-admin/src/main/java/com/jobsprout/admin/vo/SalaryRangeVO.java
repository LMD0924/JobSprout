package com.jobsprout.admin.vo;

import lombok.Data;

/** 投递职位的薪资分布档位。 */
@Data
public class SalaryRangeVO {

    private String range;

    private long count;
}
