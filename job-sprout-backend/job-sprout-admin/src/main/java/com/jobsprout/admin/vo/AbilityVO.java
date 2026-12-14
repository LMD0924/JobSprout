package com.jobsprout.admin.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 个人能力雷达。 */
@Data
public class AbilityVO {

    private List<AbilityDimensionVO> dimensions = new ArrayList<>();
}
