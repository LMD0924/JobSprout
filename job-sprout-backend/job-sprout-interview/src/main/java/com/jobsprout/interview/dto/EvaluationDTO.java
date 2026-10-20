package com.jobsprout.interview.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 企业对候选人提交的面试评价。 */
@Data
public class EvaluationDTO {

    @NotNull(message = "请选择评分")
    @Min(value = 1, message = "评分最低 1 分")
    @Max(value = 5, message = "评分最高 5 分")
    private Integer rating;

    /** 录用结论：pass 通过 / fail 不通过 / pending 待定 */
    @NotNull(message = "请选择录用结果")
    private String result;

    private String strengths;
    private String weaknesses;
    private String suggestion;
}
