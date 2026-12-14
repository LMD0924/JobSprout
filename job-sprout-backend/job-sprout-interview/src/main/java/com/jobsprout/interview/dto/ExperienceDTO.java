package com.jobsprout.interview.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 学生创建面经请求。 */
@Data
public class ExperienceDTO {
    @NotBlank(message = "公司名称不能为空")
    @Size(max = 100, message = "公司名称不能超过 100 个字符")
    private String companyName;
    @NotBlank(message = "职位名称不能为空")
    @Size(max = 100, message = "职位名称不能超过 100 个字符")
    private String jobTitle;
    @NotBlank(message = "面经内容不能为空")
    private String experienceContent;
    @Min(value = 1, message = "难度评分范围为 1-5")
    @Max(value = 5, message = "难度评分范围为 1-5")
    private Integer rating;
    @Size(max = 500, message = "标签不能超过 500 个字符")
    private String tags;
    /** 1=匿名发布，默认公开。 */
    private Integer isAnonymous;
}
