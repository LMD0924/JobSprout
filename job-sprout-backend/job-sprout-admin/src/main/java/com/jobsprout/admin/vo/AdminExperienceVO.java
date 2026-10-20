package com.jobsprout.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminExperienceVO {

    private Long id;

    private Long userId;

    private String companyName;

    private String jobTitle;

    private String experienceContent;

    private Integer rating;

    private String tags;

    private Integer auditStatus;

    private LocalDateTime createTime;

    private String authorName;
}
