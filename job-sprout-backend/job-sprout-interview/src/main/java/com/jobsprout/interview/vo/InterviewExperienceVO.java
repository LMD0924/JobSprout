package com.jobsprout.interview.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 面经及作者展示信息。 */
@Data
public class InterviewExperienceVO {
    private Long id;
    private Long userId;
    private String companyName;
    private String jobTitle;
    private String experienceContent;
    private Integer rating;
    private String tags;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String authorName;
    private String authorAvatar;
}
