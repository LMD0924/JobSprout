package com.jobsprout.job.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 职位展示对象，包含企业名称、logo 及当前用户是否已收藏。 */
@Data
public class JobVO {
    private Long id;
    private Long companyId;
    private String title;
    private String description;
    private String responsibilities;
    private String requirements;
    private String bonus;
    private String salary;
    private Integer salaryMin;
    private Integer salaryMax;
    private String location;
    private String city;
    private String education;
    private String experience;
    private String type;
    private String nature;
    private String tags;
    private Integer hiringCount;
    private Integer status;
    private Integer auditStatus;
    private String auditRemark;
    private Integer hot;
    private String color;
    private LocalDateTime publishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private String companyName;
    private String companyLogo;
    private String industry;
    private String scale;
    private Integer applyCount;
    private Boolean isFavorited;
}
