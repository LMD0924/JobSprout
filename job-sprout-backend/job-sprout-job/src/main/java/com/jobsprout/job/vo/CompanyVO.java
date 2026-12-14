package com.jobsprout.job.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 企业信息展示对象。 */
@Data
public class CompanyVO {
    private Long id;
    private Long userId;
    private String companyName;
    private String logo;
    /** 营业执照图片地址。 */
    private String licenseUrl;
    private String industry;
    private String size;
    private String description;
    private String address;
    private String city;
    private String intro;
    private String website;
    private String contactName;
    private String contactPhone;
    private String contactEmail;
    private Integer status;
    /** 信誉度（满分 100）。 */
    private Integer creditScore;
    private Integer auditStatus;
    private String auditRemark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
