package com.jobsprout.resume.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 学生接受或拒绝 Offer 的请求参数。 */
@Data
public class OfferRespondDTO {
    @NotNull(message = "accept 不能为空")
    private Boolean accept;
}
