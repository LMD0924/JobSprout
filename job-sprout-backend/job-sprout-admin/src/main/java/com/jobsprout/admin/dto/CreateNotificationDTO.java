package com.jobsprout.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateNotificationDTO {

    @NotBlank(message = "通知标题不能为空")
    @Size(max = 50, message = "标题不能超过 50 字")
    private String title;

    @NotBlank(message = "通知内容不能为空")
    @Size(max = 500, message = "内容不能超过 500 字")
    private String content;

    private String type = "system";

    private Boolean targetAll;

    // all=全部用户，STUDENT=普通用户，COMPANY=企业，ADMIN=管理员（兼容旧值 student/company）
    private String audience;
}
