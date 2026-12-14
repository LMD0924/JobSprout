package com.jobsprout.admin.vo;

import lombok.Data;

/** 能力雷达单个维度，score 为 0-100。 */
@Data
public class AbilityDimensionVO {

    private String name;

    private int score;
}
