package com.jobsprout.job.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.job.entity.JobFavoriteEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Update;
import java.util.List;

/** 职位收藏数据访问层。 */
@Mapper
public interface JobFavoriteMapper extends BaseMapper<JobFavoriteEntity> {

    @Insert("INSERT INTO job_favorite(user_id, job_id, deleted) VALUES(#{userId}, #{jobId}, 0) "
            + "ON DUPLICATE KEY UPDATE deleted = 0, update_time = CURRENT_TIMESTAMP")
    int saveFavorite(@Param("userId") Long userId, @Param("jobId") Long jobId);

    @Update("UPDATE job_favorite SET deleted = 1, update_time = CURRENT_TIMESTAMP WHERE user_id = #{userId} AND job_id = #{jobId} AND deleted = 0")
    int removeFavorite(@Param("userId") Long userId, @Param("jobId") Long jobId);

    @Select("SELECT job_id FROM job_favorite WHERE user_id = #{userId} AND deleted = 0")
    List<Long> selectFavoriteJobIds(@Param("userId") Long userId);

    /** 判断用户是否已收藏某职位。 */
    @Select("SELECT COUNT(1) FROM job_favorite WHERE user_id = #{userId} AND job_id = #{jobId} AND deleted = 0")
    long countFavorite(@Param("userId") Long userId, @Param("jobId") Long jobId);
}
