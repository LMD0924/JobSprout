package com.jobsprout.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminJobVO {

    private Long id;

    private Long companyId;

    private String title;

    private String salary;

    private String city;

    private Integer status;

    private Integer auditStatus;

    private String auditRemark;

    private String companyName;

    private String industry;

    private String scale;

    private String description;

    private String requirements;

    private String experience;

    private String education;

    private String tags;

    private String color;

    private Integer applyCount;

    private LocalDateTime createTime;
}
