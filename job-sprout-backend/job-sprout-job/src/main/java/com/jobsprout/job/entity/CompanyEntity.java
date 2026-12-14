package com.jobsprout.job.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** company_info 表实体。 */
@Data
@TableName("company_info")
public class CompanyEntity {
    @TableId(value = "id", type = IdType.AUTO)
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
    @TableLogic
    private Integer deleted;
}
