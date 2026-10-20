package com.jobsprout.job.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** 更新企业信息的请求参数。 */
@Data
public class CompanyDTO {
    @NotBlank(message = "公司名称不能为空")
    @Size(max = 100, message = "公司名称不能超过 100 个字符")
    private String companyName;
    @Size(max = 500, message = "logo 地址不能超过 500 个字符")
    private String logo;
    /** 营业执照图片地址。 */
    @Size(max = 500, message = "营业执照图片地址不能超过 500 个字符")
    private String licenseUrl;
    @Size(max = 50, message = "所属行业不能超过 50 个字符")
    private String industry;
    @Size(max = 30, message = "公司规模不能超过 30 个字符")
    private String size;
    private String description;
    @Size(max = 200, message = "地址不能超过 200 个字符")
    private String address;
    private String city;
    private String intro;
    @Size(max = 200, message = "网站不能超过 200 个字符")
    private String website;
    @Size(max = 50, message = "联系人不能超过 50 个字符")
    private String contactName;
    @Size(max = 20, message = "联系电话不能超过 20 个字符")
    private String contactPhone;
    @Email(message = "联系邮箱格式不正确")
    private String contactEmail;
}
