package com.jobsprout.admin.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminCompanyVO {

    private Long id;
    private String licenseUrl;

    private Long userId;

    private String companyName;

    private String industry;

    private String size;

    private Integer status;

    private Integer auditStatus;

    private String auditRemark;

    private String contactName;

    private String contactPhone;

    private LocalDateTime createTime;
}
