package com.jobsprout.job.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 创建或更新职位的请求参数。 */
@Data
public class JobDTO {
    @NotBlank(message = "职位名称不能为空")
    @Size(max = 100, message = "职位名称不能超过 100 个字符")
    private String title;
    private String description;
    private String responsibilities;
    private String requirements;
    private String bonus;
    private String salary;
    private Integer salaryMin;
    private Integer salaryMax;
    private String location;
    private String city;
    private String education;
    private String experience;
    private String type;
    private String nature;
    @Size(max = 500, message = "标签不能超过 500 个字符")
    private String tags;
    private Integer hiringCount;
    private Integer hot;
    private String color;
}
