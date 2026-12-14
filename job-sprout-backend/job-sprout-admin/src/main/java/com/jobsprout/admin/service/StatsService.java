package com.jobsprout.admin.service;

import com.jobsprout.admin.vo.*;

import java.util.List;

/** 数据统计服务：个人驾驶舱、企业招聘漏斗、审计风控看板。 */
public interface StatsService {

    // ==================== A. 个人求职数据驾驶舱 ====================

    MyOverviewVO getMyOverview(Long userId);

    MyFunnelVO getMyFunnel(Long userId);

    List<TrendPointVO> getMyTrend(Long userId);

    List<SalaryRangeVO> getMySalary(Long userId);

    AbilityVO getMyAbility(Long userId);

    // ==================== B. 企业招聘漏斗 ====================

    CompanyFunnelVO getCompanyFunnel(Long userId);

    CompanyOverviewVO getCompanyOverview(Long userId);

    // ==================== C. 审计风控看板 ====================

    AuditOverviewVO getAuditOverview();

    List<RiskItemVO> getAuditRisk();

    List<AuditTrendPointVO> getAuditTrend();
}
