package com.jobsprout.job.service;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.job.entity.CompanyEntity;

/** 所有职位发布入口共用同一审核规则，不能通过另一组接口绕过。 */
public final class CompanyPublishingPolicy {
    private CompanyPublishingPolicy() { }

    public static void requireApproved(CompanyEntity company) {
        if (company == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "请先完善企业资料并提交审核");
        }
        if (!Integer.valueOf(1).equals(company.getStatus())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "企业已被冻结，不能发布职位");
        }
        if (!Integer.valueOf(1).equals(company.getAuditStatus())) {
            String reason = company.getAuditRemark();
            throw new BusinessException(ResultCode.FORBIDDEN, "企业审核尚未通过，不能发布职位"
                    + (reason == null || reason.isBlank() ? "" : "：" + reason));
        }
    }
}
