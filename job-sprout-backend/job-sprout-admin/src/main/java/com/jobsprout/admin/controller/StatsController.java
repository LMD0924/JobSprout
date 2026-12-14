package com.jobsprout.admin.controller;

import com.jobsprout.admin.service.StatsService;
import com.jobsprout.admin.vo.*;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 数据统计接口（学生 / 企业 / 管理员共用）。
 *
 * <p>注意：本控制器使用独立前缀 /api/stats，网关需要新增路由 /api/stats/** 转发到
 * job-sprout-admin 服务。现有 /api/admin/** 路由仅管理员可访问，不适合作为本组接口前缀。
 * 用户 ID 与角色由网关注入的 X-User-Id / X-Role 请求头提供。
 */
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    // ==================== A. 个人求职数据驾驶舱 ====================

    /** 当前用户求职概览。 */
    @GetMapping("/my/overview")
    public Result<MyOverviewVO> myOverview(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(statsService.getMyOverview(requireUserId(userId)));
    }

    /** 当前用户求职漏斗。 */
    @GetMapping("/my/funnel")
    public Result<MyFunnelVO> myFunnel(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(statsService.getMyFunnel(requireUserId(userId)));
    }

    /** 最近 30 天投递趋势。 */
    @GetMapping("/my/trend")
    public Result<List<TrendPointVO>> myTrend(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(statsService.getMyTrend(requireUserId(userId)));
    }

    /** 投递职位薪资分布。 */
    @GetMapping("/my/salary")
    public Result<List<SalaryRangeVO>> mySalary(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(statsService.getMySalary(requireUserId(userId)));
    }

    /** 个人能力雷达。 */
    @GetMapping("/my/ability")
    public Result<AbilityVO> myAbility(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(statsService.getMyAbility(requireUserId(userId)));
    }

    // ==================== B. 企业招聘漏斗 ====================

    /** 当前用户所属企业的招聘漏斗。 */
    @GetMapping("/company/funnel")
    public Result<CompanyFunnelVO> companyFunnel(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(statsService.getCompanyFunnel(requireUserId(userId)));
    }

    /** 当前用户所属企业的招聘概览。 */
    @GetMapping("/company/overview")
    public Result<CompanyOverviewVO> companyOverview(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(statsService.getCompanyOverview(requireUserId(userId)));
    }

    // ==================== C. 审计风控看板（管理员） ====================

    /** 审计风控概览。 */
    @GetMapping("/audit/overview")
    public Result<AuditOverviewVO> auditOverview(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(statsService.getAuditOverview());
    }

    /** 异常行为列表。 */
    @GetMapping("/audit/risk")
    public Result<List<RiskItemVO>> auditRisk(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(statsService.getAuditRisk());
    }

    /** 最近 7 天操作量趋势。 */
    @GetMapping("/audit/trend")
    public Result<List<AuditTrendPointVO>> auditTrend(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(statsService.getAuditTrend());
    }

    // ==================== 权限校验工具方法 ====================

    private Long requireUserId(String value) {
        try {
            if (value == null || value.isBlank()) {
                throw new NumberFormatException();
            }
            return Long.valueOf(value);
        } catch (NumberFormatException ex) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
    }

    private void requireAdmin(String role) {
        if (!"ADMIN".equalsIgnoreCase(role)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "仅管理员可操作");
        }
    }
}
