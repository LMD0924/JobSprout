package com.jobsprout.admin.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.admin.dto.CreateNotificationDTO;
import com.jobsprout.admin.dto.SettingsDTO;
import com.jobsprout.admin.entity.SystemSettings;
import com.jobsprout.admin.entity.NotificationBroadcast;
import com.jobsprout.admin.mapper.NotificationBroadcastMapper;
import java.time.LocalDateTime;
import com.jobsprout.admin.mapper.AdminMapper;
import com.jobsprout.admin.service.AdminService;
import com.jobsprout.admin.vo.*;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminMapper adminMapper;
    private final NotificationBroadcastMapper broadcastMapper;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // ==================== 数据看板 ====================

    @Override
    public AdminDashboardVO getDashboard() {
        AdminDashboardVO vo = new AdminDashboardVO();
        vo.setTotalUsers(adminMapper.countUsers());
        vo.setTotalJobs(adminMapper.countJobs());
        vo.setTotalCompanies(adminMapper.countCompanies());
        vo.setTotalApplies(adminMapper.countApplies());
        vo.setTodayUsers(adminMapper.countTodayUsers());
        vo.setTodayJobs(adminMapper.countTodayJobs());
        vo.setTodayApplies(adminMapper.countTodayApplies());
        vo.setPendingJobs(adminMapper.countPendingJobs());
        vo.setPendingCompanies(adminMapper.countPendingCompanies());

        long usersBefore = adminMapper.countUsersBeforeToday();
        long jobsBefore = adminMapper.countJobsBeforeToday();
        long appliesBefore = adminMapper.countAppliesBeforeToday();
        vo.setUserGrowthRate(growthRate(vo.getTodayUsers(), usersBefore));
        vo.setJobGrowthRate(growthRate(vo.getTodayJobs(), jobsBefore));
        vo.setApplyGrowthRate(growthRate(vo.getTodayApplies(), appliesBefore));
        return vo;
    }

    private double growthRate(long today, long before) {
        if (before <= 0) {
            return today > 0 ? 100.0 : 0.0;
        }
        return Math.round((today * 100.0 / before) * 100.0) / 100.0;
    }

    @Override
    public DashboardTrendVO getDashboardTrend(String range) {
        int days = "month".equalsIgnoreCase(range) ? 30 : 7;
        List<Map<String, Object>> userTrend = adminMapper.selectUserTrend(days);
        List<Map<String, Object>> jobTrend = adminMapper.selectJobTrend(days);
        List<Map<String, Object>> applyTrend = adminMapper.selectApplyTrend(days);

        Map<String, Long> userMap = toCountMap(userTrend);
        Map<String, Long> jobMap = toCountMap(jobTrend);
        Map<String, Long> applyMap = toCountMap(applyTrend);

        List<String> dates = new ArrayList<>();
        List<Long> users = new ArrayList<>();
        List<Long> jobs = new ArrayList<>();
        List<Long> applies = new ArrayList<>();

        LocalDate today = LocalDate.now();
        for (int i = days - 1; i >= 0; i--) {
            String dateStr = today.minusDays(i).format(DATE_FMT);
            dates.add(dateStr);
            users.add(userMap.getOrDefault(dateStr, 0L));
            jobs.add(jobMap.getOrDefault(dateStr, 0L));
            applies.add(applyMap.getOrDefault(dateStr, 0L));
        }

        DashboardTrendVO vo = new DashboardTrendVO();
        vo.setDates(dates);
        vo.setUsers(users);
        vo.setJobs(jobs);
        vo.setApplies(applies);
        return vo;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Long> toCountMap(List<Map<String, Object>> rows) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            Object dateObj = row.get("date");
            String dateStr = dateObj == null ? null : dateObj.toString();
            Object countObj = row.get("count");
            long count = countObj == null ? 0L : ((Number) countObj).longValue();
            map.put(dateStr, count);
        }
        return map;
    }

    // ==================== 用户管理 ====================

    @Override
    public IPage<AdminUserVO> getUserPage(long current, long size, String search) {
        Page<AdminUserVO> page = new Page<>(current, size);
        return adminMapper.selectUserPage(page, search);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值非法");
        }
        int rows = adminMapper.updateUserStatus(id, status);
        if (rows == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        int rows = adminMapper.deleteUser(id);
        if (rows == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
    }

    // ==================== 职位审核 ====================

    @Override
    public IPage<AdminJobVO> getJobPage(long current, long size) {
        Page<AdminJobVO> page = new Page<>(current, size);
        return adminMapper.selectJobPage(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditJob(Long id, String action, String reason) {
        int auditStatus = parseAuditAction(action);
        if (auditStatus == 2 && (reason == null || reason.isBlank())) throw new BusinessException("请填写审核未通过的原因");
        int rows = adminMapper.auditJob(id, auditStatus, reason);
        if (rows == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "职位不存在");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateJobStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值非法");
        }
        int rows = adminMapper.updateJobStatus(id, status);
        if (rows == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "职位不存在");
        }
    }

    // ==================== 企业管理 ====================

    @Override
    public IPage<AdminCompanyVO> getCompanyPage(long current, long size) {
        Page<AdminCompanyVO> page = new Page<>(current, size);
        return adminMapper.selectCompanyPage(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditCompany(Long id, String action, String reason) {
        int auditStatus = parseAuditAction(action);
        if (auditStatus == 2 && (reason == null || reason.isBlank())) throw new BusinessException("请填写审核未通过的原因");
        int rows = adminMapper.auditCompany(id, auditStatus, reason);
        if (rows == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "企业不存在");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCompanyStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值非法");
        }
        int rows = adminMapper.updateCompanyStatus(id, status);
        if (rows == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "企业不存在");
        }
    }

    @Override
    public IPage<AdminExperienceVO> getExperiencePage(long current, long size) {
        Page<AdminExperienceVO> page = new Page<>(current, size);
        return adminMapper.selectExperiencePage(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditExperience(Long id, String action) {
        int auditStatus = parseAuditAction(action);
        int rows = adminMapper.auditExperience(id, auditStatus);
        if (rows == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "面经不存在");
        }
    }

    private int parseAuditAction(String action) {
        if (action == null || action.isBlank()) {
            throw new BusinessException("审核操作不能为空");
        }
        String a = action.trim().toLowerCase();
        if ("approve".equals(a)) {
            return 1;
        }
        if ("reject".equals(a)) {
            return 2;
        }
        throw new BusinessException("审核操作非法，仅支持 approve/reject");
    }

    // ==================== 投递管理 ====================

    @Override
    public IPage<AdminApplyVO> getApplyPage(long current, long size) {
        Page<AdminApplyVO> page = new Page<>(current, size);
        return adminMapper.selectApplyPage(page);
    }

    // ==================== 聊天监控 ====================

    @Override
    public IPage<AdminChatSessionVO> getChatSessionPage(long current, long size) {
        Page<AdminChatSessionVO> page = new Page<>(current, size);
        return adminMapper.selectChatSessionPage(page);
    }

    @Override
    public IPage<AdminChatMessageVO> getChatMessages(long current, long size, Long sessionId) {
        if (sessionId == null) {
            throw new BusinessException("会话 ID 不能为空");
        }
        Page<AdminChatMessageVO> page = new Page<>(current, size);
        return adminMapper.selectChatMessages(page, sessionId);
    }

    // ==================== 消息通知 ====================

    @Override
    public IPage<NotificationVO> getNotificationPage(long current, long size) {
        Page<NotificationVO> page = new Page<>(current, size);
        return adminMapper.selectNotificationPage(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createNotification(CreateNotificationDTO dto, Long senderId) {
        String type = dto.getType() == null ? "system" : dto.getType();
        String audience = dto.getAudience() == null ? "all" : dto.getAudience();
        // 接收对象统一为角色标识；兼容旧值 student/company
        if ("student".equalsIgnoreCase(audience)) audience = "STUDENT";
        if ("company".equalsIgnoreCase(audience)) audience = "COMPANY";
        if ("admin".equalsIgnoreCase(audience)) audience = "ADMIN";
        if (!List.of("all", "STUDENT", "COMPANY", "ADMIN").contains(audience)) {
            throw new BusinessException("接收对象不合法");
        }
        if (!List.of("system", "announce", "activity").contains(type)) {
            throw new BusinessException("公告类型不合法");
        }
        // 一次群发只保存一条后台记录，用户通知通过 broadcast_id 关联。
        NotificationBroadcast broadcast = new NotificationBroadcast();
        broadcast.setTitle(dto.getTitle());
        broadcast.setContent(dto.getContent());
        broadcast.setType(type);
        broadcast.setAudience(audience);
        broadcast.setSenderId(senderId);
        broadcast.setTargetCount(0);
        broadcast.setStatus(1);
        broadcast.setDeleted(0);
        broadcast.setCreateTime(LocalDateTime.now());
        broadcast.setUpdateTime(broadcast.getCreateTime());
        broadcastMapper.insert(broadcast);
        int count = "all".equals(audience)
                ? adminMapper.insertNotificationsForAll(broadcast.getId(), dto.getTitle(), dto.getContent(), type)
                : adminMapper.insertNotificationsForRole(broadcast.getId(), dto.getTitle(), dto.getContent(), type, audience);
        broadcast.setTargetCount(count);
        broadcastMapper.updateById(broadcast);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNotification(Long id) {
        NotificationBroadcast broadcast = broadcastMapper.selectById(id);
        if (broadcast == null) throw new BusinessException(ResultCode.NOT_FOUND, "公告不存在");
        // 保留群发历史，并将该批次下的所有用户通知撤回。
        broadcast.setStatus(0);
        broadcast.setUpdateTime(LocalDateTime.now());
        broadcastMapper.updateById(broadcast);
        adminMapper.deleteNotificationsByBroadcast(id);
    }

    // ==================== 系统配置 ====================

    @Override
    public Map<String, String> getSettings() {
        List<SystemSettings> list = adminMapper.selectAllSettings();
        Map<String, String> map = new LinkedHashMap<>();
        for (SystemSettings s : list) {
            map.put(s.getSettingKey(), s.getSettingValue());
        }
        return map;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateSettings(SettingsDTO dto) {
        if (dto.getSettings() == null || dto.getSettings().isEmpty()) {
            throw new BusinessException("配置项不能为空");
        }
        for (Map.Entry<String, String> entry : dto.getSettings().entrySet()) {
            adminMapper.upsertSetting(entry.getKey(), entry.getValue(), null);
        }
    }
}
