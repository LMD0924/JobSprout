package com.jobsprout.admin.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jobsprout.admin.entity.SystemSettings;
import com.jobsprout.admin.vo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Insert;

import java.util.List;
import java.util.Map;

@Mapper
public interface AdminMapper {

    // ==================== 统计计数 ====================

    @Select("SELECT COUNT(*) FROM sys_user WHERE deleted = 0")
    long countUsers();

    @Select("SELECT COUNT(*) FROM job WHERE deleted = 0")
    long countJobs();

    @Select("SELECT COUNT(*) FROM company_info WHERE deleted = 0")
    long countCompanies();

    @Select("SELECT COUNT(*) FROM job_apply WHERE deleted = 0")
    long countApplies();

    @Select("SELECT COUNT(*) FROM sys_user WHERE deleted = 0 AND DATE(create_time) = CURDATE()")
    long countTodayUsers();

    @Select("SELECT COUNT(*) FROM job WHERE deleted = 0 AND DATE(create_time) = CURDATE()")
    long countTodayJobs();

    @Select("SELECT COUNT(*) FROM job_apply WHERE deleted = 0 AND DATE(apply_time) = CURDATE()")
    long countTodayApplies();

    @Select("SELECT COUNT(*) FROM job WHERE deleted = 0 AND audit_status = 0")
    long countPendingJobs();

    @Select("SELECT COUNT(*) FROM company_info WHERE deleted = 0 AND audit_status = 0")
    long countPendingCompanies();

    // ==================== 昨日计数（用于增长率） ====================

    @Select("SELECT COUNT(*) FROM sys_user WHERE deleted = 0 AND create_time < CURDATE()")
    long countUsersBeforeToday();

    @Select("SELECT COUNT(*) FROM job WHERE deleted = 0 AND create_time < CURDATE()")
    long countJobsBeforeToday();

    @Select("SELECT COUNT(*) FROM job_apply WHERE deleted = 0 AND apply_time < CURDATE()")
    long countAppliesBeforeToday();

    // ==================== 分页查询 ====================

    @Select("""
            <script>
            SELECT id, username, nickname, role, email, phone, avatar, status, create_time
            FROM sys_user
            WHERE deleted = 0
            <if test="search != null and search != ''">
                AND (username LIKE CONCAT('%', #{search}, '%')
                  OR nickname LIKE CONCAT('%', #{search}, '%')
                  OR email LIKE CONCAT('%', #{search}, '%')
                  OR phone LIKE CONCAT('%', #{search}, '%'))
            </if>
            ORDER BY create_time DESC
            </script>
            """)
    IPage<AdminUserVO> selectUserPage(IPage<AdminUserVO> page, @Param("search") String search);

    @Select("""
            SELECT j.id, j.company_id, j.title, j.salary, j.city, j.status,
                   j.audit_status, j.audit_remark, j.description, j.requirements,
                   j.experience, j.education, j.tags, j.color,
                   c.company_name, c.industry, c.size,
                   (SELECT COUNT(*) FROM job_apply a WHERE a.job_id = j.id AND a.deleted = 0) AS apply_count,
                   j.create_time
            FROM job j
            LEFT JOIN company_info c ON j.company_id = c.id AND c.deleted = 0
            WHERE j.deleted = 0
            ORDER BY j.create_time DESC
            """)
    IPage<AdminJobVO> selectJobPage(IPage<AdminJobVO> page);

    @Select("""
            SELECT id, user_id, company_name, industry, size, status, license_url,
                   audit_status, audit_remark, contact_name, contact_phone, create_time
            FROM company_info
            WHERE deleted = 0
            ORDER BY create_time DESC
            """)
    IPage<AdminCompanyVO> selectCompanyPage(IPage<AdminCompanyVO> page);

    @Select("""
            SELECT a.id, a.job_id, a.user_id, a.company_id, a.status, a.apply_time,
                   j.title AS job_title, c.company_name, u.nickname AS student_name
            FROM job_apply a
            LEFT JOIN job j ON a.job_id = j.id AND j.deleted = 0
            LEFT JOIN company_info c ON a.company_id = c.id AND c.deleted = 0
            LEFT JOIN sys_user u ON a.user_id = u.id AND u.deleted = 0
            WHERE a.deleted = 0
            ORDER BY a.apply_time DESC
            """)
    IPage<AdminApplyVO> selectApplyPage(IPage<AdminApplyVO> page);

    @Select("""
            SELECT s.id, s.user1_id, s.user2_id, s.last_message, s.last_message_time,
                   s.create_time, u1.nickname AS user1_name, u2.nickname AS user2_name,
                   u1.role AS user1_role, u2.role AS user2_role,
                   s.company_id AS companyId, ci.company_name AS companyName,
                   (SELECT COUNT(*) FROM chat_message cm WHERE cm.session_id = s.id AND cm.deleted = 0) AS messageCount
            FROM chat_session s
            LEFT JOIN sys_user u1 ON s.user1_id = u1.id AND u1.deleted = 0
            LEFT JOIN sys_user u2 ON s.user2_id = u2.id AND u2.deleted = 0
            LEFT JOIN company_info ci ON s.company_id = ci.id AND ci.deleted = 0
            WHERE s.deleted = 0
            ORDER BY s.last_message_time DESC
            """)
    IPage<AdminChatSessionVO> selectChatSessionPage(IPage<AdminChatSessionVO> page);

    @Select("""
            SELECT m.id, m.session_id, m.sender_id, m.content, m.type, m.is_read,
                   m.create_time, u.nickname AS sender_name
            FROM chat_message m
            LEFT JOIN sys_user u ON m.sender_id = u.id AND u.deleted = 0
            WHERE m.deleted = 0 AND m.session_id = #{sessionId}
            ORDER BY m.create_time ASC
            """)
    IPage<AdminChatMessageVO> selectChatMessages(IPage<AdminChatMessageVO> page, @Param("sessionId") Long sessionId);

    @Select("""
            SELECT id, title, content, type, audience, target_count AS targetCount,
                   status, create_time
            FROM notification_broadcast
            WHERE deleted = 0
            ORDER BY create_time DESC
            """)
    IPage<NotificationVO> selectNotificationPage(IPage<NotificationVO> page);

    @Select("""
            SELECT e.id, e.user_id, e.company_name, e.job_title, e.experience_content,
                   e.rating, e.tags, e.audit_status, e.create_time, u.nickname AS author_name
            FROM interview_experience e
            LEFT JOIN sys_user u ON e.user_id = u.id AND u.deleted = 0
            WHERE e.deleted = 0
            ORDER BY e.create_time DESC
            """)
    IPage<AdminExperienceVO> selectExperiencePage(IPage<AdminExperienceVO> page);

    // ==================== 趋势统计 ====================

    @Select("""
            SELECT DATE(create_time) AS date, COUNT(*) AS count
            FROM sys_user
            WHERE deleted = 0 AND create_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY)
            GROUP BY DATE(create_time)
            ORDER BY date
            """)
    List<Map<String, Object>> selectUserTrend(@Param("days") int days);

    @Select("""
            SELECT DATE(create_time) AS date, COUNT(*) AS count
            FROM job
            WHERE deleted = 0 AND create_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY)
            GROUP BY DATE(create_time)
            ORDER BY date
            """)
    List<Map<String, Object>> selectJobTrend(@Param("days") int days);

    @Select("""
            SELECT DATE(apply_time) AS date, COUNT(*) AS count
            FROM job_apply
            WHERE deleted = 0 AND apply_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY)
            GROUP BY DATE(apply_time)
            ORDER BY date
            """)
    List<Map<String, Object>> selectApplyTrend(@Param("days") int days);

    // ==================== 写操作 ====================

    @Update("UPDATE sys_user SET status = #{status} WHERE id = #{id} AND deleted = 0")
    int updateUserStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE sys_user SET deleted = 1 WHERE id = #{id} AND deleted = 0")
    int deleteUser(@Param("id") Long id);

    @Update("""
            UPDATE job SET audit_status = #{auditStatus}, audit_remark = #{auditRemark}
            WHERE id = #{id} AND deleted = 0
            """)
    int auditJob(@Param("id") Long id, @Param("auditStatus") Integer auditStatus, @Param("auditRemark") String auditRemark);

    @Update("UPDATE job SET status = #{status} WHERE id = #{id} AND deleted = 0")
    int updateJobStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("""
            UPDATE company_info SET audit_status = #{auditStatus}, audit_remark = #{auditRemark}
            WHERE id = #{id} AND deleted = 0
            """)
    int auditCompany(@Param("id") Long id, @Param("auditStatus") Integer auditStatus, @Param("auditRemark") String auditRemark);

    @Update("UPDATE company_info SET status = #{status} WHERE id = #{id} AND deleted = 0")
    int updateCompanyStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE interview_experience SET audit_status = #{auditStatus} WHERE id = #{id} AND deleted = 0")
    int auditExperience(@Param("id") Long id, @Param("auditStatus") Integer auditStatus);

    @Insert("""
            INSERT INTO notification (user_id, title, content, type, is_read)
            VALUES (#{userId}, #{title}, #{content}, #{type}, 0)
            """)
    int insertNotification(@Param("userId") Long userId, @Param("title") String title,
                           @Param("content") String content, @Param("type") String type);

    @Insert("""
            INSERT INTO notification (user_id, broadcast_id, title, content, type, is_read)
            SELECT id, #{broadcastId}, #{title}, #{content}, #{type}, 0
            FROM sys_user WHERE deleted = 0
            """)
    int insertNotificationsForAll(@Param("broadcastId") Long broadcastId, @Param("title") String title,
                                  @Param("content") String content, @Param("type") String type);

    @Insert("""
            INSERT INTO notification (user_id, broadcast_id, title, content, type, is_read)
            SELECT id, #{broadcastId}, #{title}, #{content}, #{type}, 0
            FROM sys_user WHERE deleted = 0 AND role = #{role}
            """)
    int insertNotificationsForRole(@Param("broadcastId") Long broadcastId, @Param("title") String title,
                                   @Param("content") String content, @Param("type") String type,
                                   @Param("role") String role);

    @Update("UPDATE notification SET deleted = 1 WHERE broadcast_id = #{broadcastId} AND deleted = 0")
    int deleteNotificationsByBroadcast(@Param("broadcastId") Long broadcastId);

    @Select("SELECT setting_key, setting_value FROM system_settings")
    List<SystemSettings> selectAllSettings();

    @Insert("""
            INSERT INTO system_settings (setting_key, setting_value, description)
            VALUES (#{settingKey}, #{settingValue}, #{description})
            ON DUPLICATE KEY UPDATE setting_value = #{settingValue}, description = #{description}
            """)
    int upsertSetting(@Param("settingKey") String settingKey, @Param("settingValue") String settingValue,
                      @Param("description") String description);
}
