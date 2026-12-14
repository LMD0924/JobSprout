package com.jobsprout.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.message.entity.ChatSession;
import com.jobsprout.message.vo.ChatSessionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** 聊天会话数据访问层，负责会话查询及对方用户信息关联。 */
@Mapper
public interface ChatSessionMapper extends BaseMapper<ChatSession> {

    @Select("SELECT * FROM chat_session "
            + "WHERE ((user1_id = #{userId1} AND user2_id = #{userId2}) "
            + "OR (user1_id = #{userId2} AND user2_id = #{userId1})) "
            + "AND deleted = 0 LIMIT 1")
    ChatSession selectByUserIds(@Param("userId1") Long userId1, @Param("userId2") Long userId2);

    /** 查询企业账号对应的 HR 用户 ID（用于「沟通」按钮建立会话）。 */
    @Select("SELECT user_id FROM company_info WHERE id = #{companyId} AND deleted = 0 LIMIT 1")
    Long selectHrUserIdByCompanyId(@Param("companyId") Long companyId);

    @Select("SELECT cs.id, cs.user1_id AS userId1, cs.user2_id AS userId2, cs.company_id AS companyId, "
            + "cs.status AS status, "
            + "cs.last_message AS lastMessage, cs.last_message_time AS lastMessageTime, "
            + "cs.create_time AS createTime, "
            + "CASE WHEN cs.user1_id = #{userId} THEN cs.unread_count_1 ELSE cs.unread_count_2 END AS unreadCount, "
            + "CASE WHEN cs.user1_id = #{userId} THEN u2.nickname ELSE u1.nickname END AS otherUserName, "
            + "CASE WHEN cs.user1_id = #{userId} THEN u2.avatar ELSE u1.avatar END AS otherUserAvatar "
            + "FROM chat_session cs "
            + "LEFT JOIN sys_user u1 ON u1.id = cs.user1_id AND u1.deleted = 0 "
            + "LEFT JOIN sys_user u2 ON u2.id = cs.user2_id AND u2.deleted = 0 "
            + "WHERE (cs.user1_id = #{userId} OR cs.user2_id = #{userId}) AND cs.deleted = 0 "
            + "ORDER BY cs.last_message_time DESC")
    Page<ChatSessionVO> selectSessionPage(Page<ChatSessionVO> page, @Param("userId") Long userId);
}
