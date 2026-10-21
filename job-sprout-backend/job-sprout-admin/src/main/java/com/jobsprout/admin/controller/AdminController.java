package com.jobsprout.admin.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jobsprout.admin.dto.AuditDTO;
import com.jobsprout.admin.dto.CreateNotificationDTO;
import com.jobsprout.admin.dto.SettingsDTO;
import com.jobsprout.admin.dto.StatusDTO;
import com.jobsprout.admin.service.AdminService;
import com.jobsprout.admin.service.OperationLogService;
import com.jobsprout.admin.entity.OperationLog;
import com.jobsprout.admin.vo.*;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final OperationLogService operationLogService;

    // ==================== 数据看板 ====================

    @GetMapping("/dashboard")
    public Result<AdminDashboardVO> dashboard(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(adminService.getDashboard());
    }

    @GetMapping("/dashboard/trend")
    public Result<DashboardTrendVO> dashboardTrend(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestParam(value = "range", defaultValue = "week") String range) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(adminService.getDashboardTrend(range));
    }

    // ==================== 用户管理 ====================

    @GetMapping("/users")
    public Result<IPage<AdminUserVO>> users(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "size", defaultValue = "10") long size,
            @RequestParam(value = "search", required = false) String search) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(adminService.getUserPage(page, size, search));
    }

    @PatchMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable("id") Long id,
            @Valid @RequestBody StatusDTO dto) {
        requireAdmin(role);
        requireUserId(userId);
        operationLogService.execute("修改用户状态", "用户", id, "状态=" + dto.getStatus(),
                () -> adminService.updateUserStatus(id, dto.getStatus()));
        return Result.success();
    }

    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable("id") Long id) {
        requireAdmin(role);
        requireUserId(userId);
        operationLogService.execute("删除用户", "用户", id, "逻辑删除用户",
                () -> adminService.deleteUser(id));
        return Result.success();
    }

    // ==================== 职位审核 ====================

    @GetMapping("/jobs")
    public Result<IPage<AdminJobVO>> jobs(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "size", defaultValue = "10") long size) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(adminService.getJobPage(page, size));
    }

    @PostMapping("/jobs/{id}/audit")
    public Result<Void> auditJob(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable("id") Long id,
            @Valid @RequestBody AuditDTO dto) {
        requireAdmin(role);
        requireUserId(userId);
        operationLogService.execute("审核职位", "职位", id, "审核=" + dto.getAction(),
                () -> adminService.auditJob(id, dto.getAction(), dto.getReason()));
        return Result.success();
    }

    @PatchMapping("/jobs/{id}/status")
    public Result<Void> updateJobStatus(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable("id") Long id,
            @Valid @RequestBody StatusDTO dto) {
        requireAdmin(role);
        requireUserId(userId);
        operationLogService.execute("修改职位状态", "职位", id, "状态=" + dto.getStatus(),
                () -> adminService.updateJobStatus(id, dto.getStatus()));
        return Result.success();
    }

    // ==================== 企业管理 ====================

    @GetMapping("/companies")
    public Result<IPage<AdminCompanyVO>> companies(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "size", defaultValue = "10") long size) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(adminService.getCompanyPage(page, size));
    }

    @PostMapping("/companies/{id}/audit")
    public Result<Void> auditCompany(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable("id") Long id,
            @Valid @RequestBody AuditDTO dto) {
        requireAdmin(role);
        requireUserId(userId);
        operationLogService.execute("审核企业", "企业", id, "审核=" + dto.getAction(),
                () -> adminService.auditCompany(id, dto.getAction(), dto.getReason()));
        return Result.success();
    }

    @PatchMapping("/companies/{id}/status")
    public Result<Void> updateCompanyStatus(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable("id") Long id,
            @Valid @RequestBody StatusDTO dto) {
        requireAdmin(role);
        requireUserId(userId);
        operationLogService.execute("修改企业状态", "企业", id, "状态=" + dto.getStatus(),
                () -> adminService.updateCompanyStatus(id, dto.getStatus()));
        return Result.success();
    }

    @GetMapping("/experiences")
    public Result<IPage<AdminExperienceVO>> experiences(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "size", defaultValue = "10") long size) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(adminService.getExperiencePage(page, size));
    }

    @PostMapping("/experiences/{id}/audit")
    public Result<Void> auditExperience(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable("id") Long id,
            @Valid @RequestBody AuditDTO dto) {
        requireAdmin(role);
        requireUserId(userId);
        operationLogService.execute("审核面经", "面经", id, "审核=" + dto.getAction(),
                () -> adminService.auditExperience(id, dto.getAction()));
        return Result.success();
    }

    // ==================== 投递管理 ====================

    @GetMapping("/applications")
    public Result<IPage<AdminApplyVO>> applications(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "size", defaultValue = "10") long size) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(adminService.getApplyPage(page, size));
    }

    // ==================== 聊天监控 ====================

    @GetMapping("/chat/sessions")
    public Result<IPage<AdminChatSessionVO>> chatSessions(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "size", defaultValue = "10") long size) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(adminService.getChatSessionPage(page, size));
    }

    @GetMapping("/chat/sessions/{id}/messages")
    public Result<IPage<AdminChatMessageVO>> chatMessages(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable("id") Long id,
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "size", defaultValue = "500") long size) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(adminService.getChatMessages(page, size, id));
    }

    // ==================== 消息通知 ====================

    @GetMapping("/notifications")
    public Result<IPage<NotificationVO>> notifications(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestParam(value = "page", defaultValue = "1") long page,
            @RequestParam(value = "size", defaultValue = "10") long size) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(adminService.getNotificationPage(page, size));
    }

    @PostMapping("/notifications")
    public Result<Void> createNotification(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @Valid @RequestBody CreateNotificationDTO dto) {
        requireAdmin(role);
        requireUserId(userId);
        operationLogService.execute("发布公告", "公告", null, "接收对象=" + dto.getAudience(),
                () -> adminService.createNotification(dto, requireUserId(userId)));
        return Result.success();
    }

    @DeleteMapping("/notifications/{id}")
    public Result<Void> deleteNotification(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable("id") Long id) {
        requireAdmin(role);
        requireUserId(userId);
        operationLogService.execute("撤回公告", "公告", id, "撤回公告及接收者通知",
                () -> adminService.deleteNotification(id));
        return Result.success();
    }

    // ==================== 系统配置 ====================

    /** 普通登录用户仅可获取品牌展示字段，不返回系统参数。 */
    @GetMapping("/branding")
    public Result<Map<String, String>> branding() {
        Map<String, String> settings = adminService.getSettings();
        return Result.success(Map.of("siteLogo", settings.getOrDefault("siteLogo", ""),
                "siteName", settings.getOrDefault("siteName", "职芽")));
    }

    @GetMapping("/settings")
    public Result<Map<String, String>> getSettings(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(adminService.getSettings());
    }

    @PutMapping("/settings")
    public Result<Void> updateSettings(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @Valid @RequestBody SettingsDTO dto) {
        requireAdmin(role);
        requireUserId(userId);
        operationLogService.execute("修改系统配置", "系统配置", null, "更新配置项数=" + dto.getSettings().size(),
                () -> adminService.updateSettings(dto));
        return Result.success();
    }

    @GetMapping("/operation-logs")
    public Result<? extends IPage<OperationLog>> operationLogs(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String search) {
        requireAdmin(role);
        requireUserId(userId);
        return Result.success(operationLogService.page(pageNum, pageSize, search));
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
