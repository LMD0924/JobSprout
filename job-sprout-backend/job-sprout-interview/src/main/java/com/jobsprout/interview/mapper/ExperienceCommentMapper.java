package com.jobsprout.interview.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.interview.entity.ExperienceComment;
import com.jobsprout.interview.vo.ExperienceCommentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** 面经评论数据访问层，关联评论用户名。 */
@Mapper
public interface ExperienceCommentMapper extends BaseMapper<ExperienceComment> {

    @Select("SELECT c.id, c.experience_id AS experienceId, c.user_id AS userId, c.content, "
            + "c.create_time AS createTime, su.nickname AS username, su.avatar AS avatar "
            + "FROM experience_comment c LEFT JOIN sys_user su ON su.id = c.user_id AND su.deleted = 0 "
            + "WHERE c.experience_id = #{experienceId} AND c.deleted = 0 ORDER BY c.create_time ASC")
    List<ExperienceCommentVO> selectByExperienceId(@Param("experienceId") Long experienceId);

    @Select("SELECT c.id, c.experience_id AS experienceId, c.user_id AS userId, c.content, "
            + "c.create_time AS createTime, su.nickname AS username, su.avatar AS avatar "
            + "FROM experience_comment c LEFT JOIN sys_user su ON su.id = c.user_id AND su.deleted = 0 "
            + "WHERE c.id = #{id} AND c.deleted = 0")
    ExperienceCommentVO selectDetailById(@Param("id") Long id);
}
