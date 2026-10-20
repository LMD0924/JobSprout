package com.jobsprout.message.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.message.entity.Notification;
import com.jobsprout.message.vo.NotificationVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/** 系统通知数据访问层。 */
@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {

    @Select("SELECT id, user_id AS userId, title, content, type, link, is_read AS isRead, create_time AS createTime "
            + "FROM notification WHERE user_id = #{userId} AND deleted = 0 "
            + "ORDER BY create_time DESC")
    Page<NotificationVO> selectNotificationPage(Page<NotificationVO> page, @Param("userId") Long userId);

    @Update("UPDATE notification SET is_read = 1 "
            + "WHERE id = #{id} AND user_id = #{userId} AND is_read = 0 AND deleted = 0")
    int markRead(@Param("userId") Long userId, @Param("id") Long id);

    @Update("UPDATE notification SET is_read = 1 "
            + "WHERE user_id = #{userId} AND is_read = 0 AND deleted = 0")
    int markAllRead(@Param("userId") Long userId);

    @Select("SELECT COUNT(1) FROM notification WHERE user_id = #{userId} AND is_read = 0 AND deleted = 0")
    long countUnread(@Param("userId") Long userId);
}
