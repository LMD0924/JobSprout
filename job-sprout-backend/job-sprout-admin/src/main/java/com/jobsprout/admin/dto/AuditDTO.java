package com.jobsprout.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuditDTO {

    @NotBlank(message = "审核操作不能为空")
    private String action;

    private String reason;
}
