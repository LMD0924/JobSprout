package com.jobsprout.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 申诉信誉度扣分记录请求。 */
@Data
public class CreditAppealDTO {
    @NotNull(message = "记录ID不能为空")
    private Long recordId;

    @NotBlank(message = "申诉理由不能为空")
    private String reason;
}
