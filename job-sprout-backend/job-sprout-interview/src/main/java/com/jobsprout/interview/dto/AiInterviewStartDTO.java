package com.jobsprout.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 开始 AI 模拟面试请求。 */
@Data
public class AiInterviewStartDTO {
    @NotBlank(message = "目标职位不能为空")
    @Size(max = 100, message = "职位名称不能超过 100 个字符")
    private String jobTitle;
    @Size(max = 100, message = "公司名称不能超过 100 个字符")
    private String companyName;
    /** 技术面/项目面/HR面，为空时根据职位自动推断。 */
    @Size(max = 50, message = "面试方向不能超过 50 个字符")
    private String direction;
}
