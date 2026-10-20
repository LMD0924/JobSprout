package com.jobsprout.interview.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/** 企业创建面试请求。 */
@Data
public class InterviewDTO {
    @NotNull(message = "职位不能为空")
    private Long jobId;
    @NotNull(message = "学生不能为空")
    private Long studentUserId;
    private Long applyId;
    @NotNull(message = "面试时间不能为空")
    private LocalDateTime interviewTime;
    @Size(max = 200, message = "面试地点不能超过 200 个字符")
    private String location;
    private String type = "onsite";
    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
