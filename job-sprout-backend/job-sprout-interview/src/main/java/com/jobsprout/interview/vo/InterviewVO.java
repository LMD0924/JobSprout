package com.jobsprout.interview.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 面试记录及职位、企业、学生展示信息。 */
@Data
public class InterviewVO {
    private Long id;
    private Long jobId;
    private Long companyId;
    private Long studentUserId;
    private Long applyId;
    private LocalDateTime interviewTime;
    private String location;
    private String type;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String jobTitle;
    private String companyName;
    private String studentName;
    private String studentAvatar;
    private Integer rating;
    private String evalResult;
    private String strengths;
    private String weaknesses;
    private String suggestion;
    private LocalDateTime evalTime;
    private String phone;
    private String email;
    private String education;
    private String school;
}
