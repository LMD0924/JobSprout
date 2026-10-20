package com.jobsprout.job.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 面试安排展示对象。 */
@Data
public class InterviewVO {
    private Long id;
    private Long jobId;
    private String jobTitle;
    private Long companyId;
    private Long studentUserId;
    private Long applyId;
    private LocalDateTime interviewTime;
    private String location;
    private String type;
    private Integer status;
    private String remark;
    private String studentName;
}
