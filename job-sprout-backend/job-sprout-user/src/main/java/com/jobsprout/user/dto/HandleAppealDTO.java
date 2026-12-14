package com.jobsprout.user.dto;

import lombok.Data;

/** 管理员处理信誉度申诉请求。 */
@Data
public class HandleAppealDTO {
    /** true=通过（撤销扣分），false=驳回。 */
    private Boolean approve;
    /** 处理备注。 */
    private String remark;
}
