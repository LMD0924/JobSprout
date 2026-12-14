package com.jobsprout.message.mapper;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 聊天生命周期数据访问：超时检测、信誉度扣分、系统通知写入。
 * 各服务共享同一数据库，故在此直接跨表操作 sys_user / company_info / notification。
 */
@Mapper
public interface ChatLifecycleMapper {

    /**
     * 查询进行中、存在待回复方、且最后消息时间早于给定时间点的会话。
     * warned=0 取尚未提醒的（用于 3 小时提醒）；
     * warned=1 取已提醒但尚未扣分的（用于 4 小时扣分）。
     * 同时返回当前信誉度，便于扣分前判断与生成通知文案。
     */
    @Select("""
            SELECT cs.id AS sessionId, cs.pending_reply_user_id AS pendingUserId,
                   cs.last_message_time AS lastMessageTime,
                   CASE WHEN cs.pending_reply_user_id = cs.user1_id THEN u1.role ELSE u2.role END AS pendingRole,
                   CASE WHEN cs.pending_reply_user_id = cs.user1_id THEN u1.credit_score ELSE u2.credit_score END AS creditScore
            FROM chat_session cs
            LEFT JOIN sys_user u1 ON u1.id = cs.user1_id AND u1.deleted = 0
            LEFT JOIN sys_user u2 ON u2.id = cs.user2_id AND u2.deleted = 0
            WHERE cs.deleted = 0 AND cs.status = 0
              AND cs.pending_reply_user_id IS NOT NULL
              AND cs.last_message_time IS NOT NULL
              AND cs.reply_warned = #{warned}
              AND cs.last_message_time < #{before}
            """)
    List<Map<String, Object>> findPendingReplySessions(@Param("before") LocalDateTime before,
                                                       @Param("warned") int warned);

    /** 标记会话已提醒（3 小时）。带 reply_warned=0 条件保证幂等。 */
    @Update("UPDATE chat_session SET reply_warned = 1 WHERE id = #{sessionId} AND reply_warned = 0 AND deleted = 0")
    int markWarned(@Param("sessionId") Long sessionId);

    /** 标记会话已扣分（4 小时）。带 reply_penalized=0 条件保证幂等。 */
    @Update("UPDATE chat_session SET reply_penalized = 1 WHERE id = #{sessionId} AND reply_penalized = 0 AND deleted = 0")
    int markPenalized(@Param("sessionId") Long sessionId);

    /** 查询用户角色，用于判断扣分落到用户表还是企业表。 */
    @Select("SELECT role FROM sys_user WHERE id = #{userId} AND deleted = 0")
    String selectUserRole(@Param("userId") Long userId);

    /** 扣普通用户信誉度（不低于 0）。 */
    @Update("UPDATE sys_user SET credit_score = GREATEST(0, credit_score - #{amount}) "
            + "WHERE id = #{userId} AND deleted = 0")
    int deductUserCredit(@Param("userId") Long userId, @Param("amount") int amount);

    /** 按企业账号 user_id 扣企业信誉度（不低于 0）。 */
    @Update("UPDATE company_info SET credit_score = GREATEST(0, credit_score - #{amount}) "
            + "WHERE user_id = #{userId} AND deleted = 0")
    int deductCompanyCredit(@Param("userId") Long userId, @Param("amount") int amount);

    /** 超时扣分后补写一条信誉度变更记录（与 user 模块的申诉处理共用 credit_record 表）。 */
    @Insert("INSERT INTO credit_record (user_id, target_type, target_id, change_value, balance_after, "
            + "reason, source, appeal_status, create_time) "
            + "VALUES (#{userId}, #{targetType}, #{targetId}, #{changeValue}, #{balanceAfter}, "
            + "#{reason}, #{source}, 0, NOW())")
    int insertCreditRecord(@Param("userId") Long userId, @Param("targetType") String targetType,
                           @Param("targetId") Long targetId, @Param("changeValue") int changeValue,
                           @Param("balanceAfter") int balanceAfter, @Param("reason") String reason,
                           @Param("source") String source);

    /** 写一条系统通知。 */
    @Insert("INSERT INTO notification (user_id, title, content, type, link, is_read, create_time) "
            + "VALUES (#{userId}, #{title}, #{content}, #{type}, #{link}, 0, NOW())")
    int insertNotification(@Param("userId") Long userId, @Param("title") String title,
                           @Param("content") String content, @Param("type") String type,
                           @Param("link") String link);
}
