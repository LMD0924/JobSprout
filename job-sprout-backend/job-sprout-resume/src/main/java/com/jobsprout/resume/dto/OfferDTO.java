package com.jobsprout.resume.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;

/** 企业发放 Offer 的请求参数；可选字段为空时从 job_apply / job 表补全。 */
@Data
public class OfferDTO {
    /** 关联投递记录，传了则从投递中补全职位与学生信息。 */
    private Long applyId;
    private Long jobId;
    private Long studentUserId;
    private String position;
    private String salary;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate onboardDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate deadline;
    private String remark;
}
