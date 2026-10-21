package com.jobsprout.admin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jobsprout.admin.dto.CreateNotificationDTO;
import com.jobsprout.admin.dto.SettingsDTO;
import com.jobsprout.admin.vo.*;

import java.util.Map;

public interface AdminService {

    // ==================== 数据看板 ====================

    AdminDashboardVO getDashboard();

    DashboardTrendVO getDashboardTrend(String range);

    // ==================== 用户管理 ====================

    IPage<AdminUserVO> getUserPage(long current, long size, String search);

    void updateUserStatus(Long id, Integer status);

    void deleteUser(Long id);

    // ==================== 职位审核 ====================

    IPage<AdminJobVO> getJobPage(long current, long size);

    void auditJob(Long id, String action, String reason);

    void updateJobStatus(Long id, Integer status);

    // ==================== 企业管理 ====================

    IPage<AdminCompanyVO> getCompanyPage(long current, long size);

    void auditCompany(Long id, String action, String reason);

    void updateCompanyStatus(Long id, Integer status);

    IPage<AdminExperienceVO> getExperiencePage(long current, long size);

    void auditExperience(Long id, String action);

    // ==================== 投递管理 ====================

    IPage<AdminApplyVO> getApplyPage(long current, long size);

    // ==================== 聊天监控 ====================

    IPage<AdminChatSessionVO> getChatSessionPage(long current, long size);

    IPage<AdminChatMessageVO> getChatMessages(long current, long size, Long sessionId);

    // ==================== 消息通知 ====================

    IPage<NotificationVO> getNotificationPage(long current, long size);

    void createNotification(CreateNotificationDTO dto, Long senderId);

    void deleteNotification(Long id);

    // ==================== 系统配置 ====================

    Map<String, String> getSettings();

    void updateSettings(SettingsDTO dto);
}
