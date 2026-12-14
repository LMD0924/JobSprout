package com.jobsprout.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.message.entity.ChatMessage;
import com.jobsprout.message.vo.ChatMessageVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/** 聊天消息数据访问层。 */
@Mapper
public interface ChatMessageMapper extends BaseMapper<ChatMessage> {

    @Select("SELECT id, session_id AS sessionId, sender_id AS senderId, content, type, is_read AS isRead, "
            + "reply_to AS replyTo, recalled, delivered, create_time AS createTime "
            + "FROM chat_message WHERE session_id = #{sessionId} AND deleted = 0 "
            + "ORDER BY create_time DESC")
    Page<ChatMessageVO> selectMessagePage(Page<ChatMessageVO> page, @Param("sessionId") Long sessionId);

    @Update("UPDATE chat_message SET is_read = 1 "
            + "WHERE session_id = #{sessionId} AND receiver_id = #{userId} AND is_read = 0 AND deleted = 0")
    int markSessionRead(@Param("sessionId") Long sessionId, @Param("userId") Long userId);

    /** 发送成功后，把会话中对方发来的消息标记为已送达。 */
    @Update("UPDATE chat_message SET delivered = 1 "
            + "WHERE session_id = #{sessionId} AND sender_id = #{senderId} AND delivered = 0 AND deleted = 0")
    int markDelivered(@Param("sessionId") Long sessionId, @Param("senderId") Long senderId);
}
