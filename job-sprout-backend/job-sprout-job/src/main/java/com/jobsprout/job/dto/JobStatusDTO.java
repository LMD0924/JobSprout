package com.jobsprout.job.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/** 切换职位上下架状态请求。 */
@Data
public class JobStatusDTO {
    @NotNull(message = "状态不能为空")
    private Integer status;
}
