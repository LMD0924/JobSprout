package com.jobsprout.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminApplyVO {

    private Long id;

    private Long jobId;

    private Long userId;

    private Long companyId;

    private Integer status;

    private LocalDateTime applyTime;

    private String jobTitle;

    private String companyName;

    private String studentName;
}
