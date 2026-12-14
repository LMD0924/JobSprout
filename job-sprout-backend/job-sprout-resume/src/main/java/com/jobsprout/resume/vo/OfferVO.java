package com.jobsprout.resume.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Offer 详情，附带职位标题、企业名称等展示信息。 */
@Data
public class OfferVO {
    private Long id;
    private Long applyId;
    private Long jobId;
    private Long companyId;
    private Long studentUserId;
    private String position;
    private String salary;
    private LocalDate onboardDate;
    private LocalDate deadline;
    /** 0=待接受 1=已接受 2=已拒绝 3=已过期。 */
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String jobTitle;
    private String companyName;
    /** 企业内部使用：企业账号 user_id，用于详情权限校验。 */
    private Long companyUserId;
}
