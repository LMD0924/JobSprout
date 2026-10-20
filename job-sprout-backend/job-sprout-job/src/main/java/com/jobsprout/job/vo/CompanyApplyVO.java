package com.jobsprout.job.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 企业端投递记录展示对象，关联职位与简历信息。 */
@Data
public class CompanyApplyVO {
    private Long id;
    private Long jobId;
    private String jobTitle;
    private Long userId;
    private Long resumeId;
    private Long companyId;
    private Integer status;
    private String remark;
    private LocalDateTime applyTime;
    private LocalDateTime updateTime;
    private String realName;
    private String phone;
    private String email;
    private String education;
    private String school;
    private String major;
    private String skills;
    private String selfIntro;
    private String avatar;
    private Integer gender;
    private java.time.LocalDate birthday;
    private String graduationYear;
    private String projectExperience;
    private String internshipExperience;
}
