package com.jobsprout.admin.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * 数据统计专用 Mapper。
 *
 * <p>全部查询使用 @Select 聚合，统一过滤 deleted = 0；operation_log 无 deleted 列，不作过滤。
 * 注意：job_apply 的时间列是 apply_time，interview/operation_log 的时间列是 create_time。
 */
@Mapper
public interface StatsMapper {

    // ==================== A. 个人求职数据驾驶舱 ====================

    /** 个人求职概览原始聚合值，响应率与平均响应天数由 Service 计算。 */
    @Select("""
            SELECT
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.user_id = #{userId} AND a.deleted = 0) AS totalApplied,
              (SELECT COUNT(*) FROM interview i
                WHERE i.student_user_id = #{userId} AND i.deleted = 0) AS interviews,
              (SELECT COUNT(*) FROM job_favorite f
                WHERE f.user_id = #{userId} AND f.deleted = 0) AS favorites,
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.user_id = #{userId} AND a.deleted = 0 AND a.status = 4) AS offers,
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.user_id = #{userId} AND a.deleted = 0 AND a.status = 0) AS pendingCount,
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.user_id = #{userId} AND a.deleted = 0 AND a.status > 0) AS responded,
              (SELECT AVG(TIMESTAMPDIFF(HOUR, a.apply_time, a.update_time) / 24.0)
                FROM job_apply a
                WHERE a.user_id = #{userId} AND a.deleted = 0 AND a.status > 0
                  AND a.update_time IS NOT NULL) AS avgResponseDays
            """)
    Map<String, Object> selectMyOverview(@Param("userId") Long userId);

    /** 个人求职漏斗：status 0=待处理 1=已查看 2=面试邀请 3=已拒绝 4=已录用。 */
    @Select("""
            SELECT
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.user_id = #{userId} AND a.deleted = 0) AS applied,
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.user_id = #{userId} AND a.deleted = 0 AND a.status >= 1) AS viewed,
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.user_id = #{userId} AND a.deleted = 0 AND a.status >= 2) AS interviewInvited,
              (SELECT COUNT(*) FROM interview i
                WHERE i.student_user_id = #{userId} AND i.deleted = 0 AND i.status <> 3) AS interviewed,
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.user_id = #{userId} AND a.deleted = 0 AND a.status = 4) AS offerReceived
            """)
    Map<String, Object> selectMyFunnel(@Param("userId") Long userId);

    /** 最近 30 天投递趋势（含当天）。 */
    @Select("""
            SELECT DATE_FORMAT(a.apply_time, '%Y-%m-%d') AS date, COUNT(*) AS count
            FROM job_apply a
            WHERE a.user_id = #{userId} AND a.deleted = 0
              AND a.apply_time >= DATE_SUB(CURDATE(), INTERVAL 29 DAY)
            GROUP BY DATE_FORMAT(a.apply_time, '%Y-%m-%d')
            ORDER BY date
            """)
    List<Map<String, Object>> selectMyApplyTrend(@Param("userId") Long userId);

    /**
     * 投递职位薪资分布。解析 job.salary 文本首个数字作为月薪下限（K）分档，
     * "面议" 等不含数字的文本单独归档。
     */
    @Select("""
            SELECT range_name AS `range`, cnt AS `count`
            FROM (
                SELECT CASE
                           WHEN s.salary_num = 0 THEN '面议'
                           WHEN s.salary_num < 10 THEN '10K以下'
                           WHEN s.salary_num < 20 THEN '10K-20K'
                           WHEN s.salary_num < 30 THEN '20K-30K'
                           WHEN s.salary_num < 50 THEN '30K-50K'
                           ELSE '50K以上'
                       END AS range_name,
                       COUNT(*) AS cnt
                FROM (
                    SELECT CASE
                               WHEN j.salary IS NULL OR j.salary = '' OR j.salary NOT REGEXP '[0-9]' THEN 0
                               ELSE CAST(REGEXP_SUBSTR(j.salary, '[0-9]+') AS UNSIGNED)
                           END AS salary_num
                    FROM job_apply a
                    INNER JOIN job j ON j.id = a.job_id AND j.deleted = 0
                    WHERE a.user_id = #{userId} AND a.deleted = 0
                ) s
                GROUP BY range_name
            ) t
            ORDER BY FIELD(range_name, '10K以下', '10K-20K', '20K-30K', '30K-50K', '50K以上', '面议')
            """)
    List<Map<String, Object>> selectMySalaryDistribution(@Param("userId") Long userId);

    /** 能力雷达原始指标；分数换算在 Service 中完成。 */
    @Select("""
            SELECT
              IFNULL((SELECT MAX(LENGTH(r.skills) - LENGTH(REPLACE(r.skills, ',', '')) + 1)
                        FROM resume r
                       WHERE r.user_id = #{userId} AND r.deleted = 0
                         AND r.skills IS NOT NULL AND r.skills <> ''), 0) AS skillCount,
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.user_id = #{userId} AND a.deleted = 0
                  AND a.apply_time >= DATE_SUB(NOW(), INTERVAL 30 DAY)) AS applyCount,
              IFNULL((SELECT AVG(i.rating) FROM interview i
                       WHERE i.student_user_id = #{userId} AND i.deleted = 0
                         AND i.rating IS NOT NULL), 0) AS avgRating,
              IFNULL((SELECT u.credit_score FROM sys_user u
                       WHERE u.id = #{userId} AND u.deleted = 0), 100) AS creditScore,
              (SELECT COUNT(*) FROM interview i
                WHERE i.student_user_id = #{userId} AND i.deleted = 0 AND i.status = 2) AS interviewCount,
              (SELECT COUNT(*) FROM job_favorite f
                WHERE f.user_id = #{userId} AND f.deleted = 0) AS favoriteCount
            """)
    Map<String, Object> selectMyAbilityRaw(@Param("userId") Long userId);

    // ==================== B. 企业招聘漏斗 ====================

    /**
     * 企业招聘漏斗。company_info.user_id 关联登录用户 ID；无企业信息时返回空结果，
     * Service 使用全 0 默认值。
     */
    @Select("""
            SELECT
              (SELECT COUNT(*) FROM job j
                WHERE j.company_id = c.id AND j.deleted = 0) AS published,
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.company_id = c.id AND a.deleted = 0) AS applications,
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.company_id = c.id AND a.deleted = 0 AND a.status >= 1) AS screened,
              (SELECT COUNT(*) FROM interview i
                WHERE i.company_id = c.id AND i.deleted = 0 AND i.status <> 3) AS interviews,
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.company_id = c.id AND a.deleted = 0 AND a.status = 4) AS offers
            FROM company_info c
            WHERE c.user_id = #{userId} AND c.deleted = 0
            ORDER BY c.id
            LIMIT 1
            """)
    Map<String, Object> selectCompanyFunnel(@Param("userId") Long userId);

    /** 企业招聘概览原始聚合值。 */
    @Select("""
            SELECT
              (SELECT COUNT(*) FROM job j
                WHERE j.company_id = c.id AND j.deleted = 0 AND j.status = 1) AS activeJobs,
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.company_id = c.id AND a.deleted = 0) AS totalApplications,
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.company_id = c.id AND a.deleted = 0 AND a.status = 0) AS pendingResumes,
              (SELECT COUNT(*) FROM interview i
                WHERE i.company_id = c.id AND i.deleted = 0 AND i.status <> 3) AS interviewCount,
              (SELECT COUNT(*) FROM job_apply a
                WHERE a.company_id = c.id AND a.deleted = 0 AND a.status >= 1) AS screened,
              (SELECT AVG(i.rating) FROM interview i
                WHERE i.company_id = c.id AND i.deleted = 0 AND i.rating IS NOT NULL) AS avgRating
            FROM company_info c
            WHERE c.user_id = #{userId} AND c.deleted = 0
            ORDER BY c.id
            LIMIT 1
            """)
    Map<String, Object> selectCompanyOverview(@Param("userId") Long userId);

    // ==================== C. 审计风控看板 ====================

    /** 审计概览；可疑 IP = 今日操作 >= 20 次或失败 >= 3 次。 */
    @Select("""
            SELECT
              (SELECT COUNT(*) FROM operation_log l
                WHERE DATE(l.create_time) = CURDATE()) AS todayOperations,
              (SELECT COUNT(*) FROM operation_log l
                WHERE DATE(l.create_time) = CURDATE() AND l.status = 0) AS failedOperations,
              (SELECT COUNT(DISTINCT l.operator_id) FROM operation_log l
                WHERE DATE(l.create_time) = CURDATE()) AS activeUsers,
              (SELECT COUNT(*) FROM (
                    SELECT l.ip FROM operation_log l
                    WHERE DATE(l.create_time) = CURDATE() AND l.ip IS NOT NULL AND l.ip <> ''
                    GROUP BY l.ip
                    HAVING COUNT(*) >= 20 OR SUM(CASE WHEN l.status = 0 THEN 1 ELSE 0 END) >= 3
               ) s) AS suspiciousIps
            """)
    Map<String, Object> selectAuditOverview();

    /** 近 1 小时异常行为：高频操作（>=5 次）或多次失败（>=2 次）。 */
    @Select("""
            SELECT l.ip AS ip,
                   l.operator_id AS userId,
                   l.operation AS operation,
                   COUNT(*) AS count,
                   SUM(CASE WHEN l.status = 0 THEN 1 ELSE 0 END) AS failedCount
            FROM operation_log l
            WHERE l.create_time >= DATE_SUB(NOW(), INTERVAL 1 HOUR)
              AND l.ip IS NOT NULL AND l.ip <> ''
            GROUP BY l.ip, l.operator_id, l.operation
            HAVING COUNT(*) >= 5 OR SUM(CASE WHEN l.status = 0 THEN 1 ELSE 0 END) >= 2
            ORDER BY count DESC, failedCount DESC
            LIMIT 50
            """)
    List<Map<String, Object>> selectAuditRisk();

    /** 最近 7 天操作量趋势（含当天）。 */
    @Select("""
            SELECT DATE_FORMAT(l.create_time, '%Y-%m-%d') AS date,
                   COUNT(*) AS total,
                   SUM(CASE WHEN l.status = 0 THEN 1 ELSE 0 END) AS failed
            FROM operation_log l
            WHERE l.create_time >= DATE_SUB(CURDATE(), INTERVAL 6 DAY)
            GROUP BY DATE_FORMAT(l.create_time, '%Y-%m-%d')
            ORDER BY date
            """)
    List<Map<String, Object>> selectAuditTrend();
}
