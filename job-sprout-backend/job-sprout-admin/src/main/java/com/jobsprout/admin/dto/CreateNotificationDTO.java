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

    // all=全部学生与企业，student=仅学生，company=仅企业
    private String audience;
}
