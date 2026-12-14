package com.jobsprout.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.user.entity.CreditRecord;
import com.jobsprout.user.vo.CreditRankingVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 信誉度数据访问层：变更记录 CRUD、排行榜查询、申诉通过后恢复积分。
 * 与消息模块共享同一数据库，故在此直接查询 sys_user / company_info。
 */
@Mapper
public interface CreditMapper extends BaseMapper<CreditRecord> {

    /** 个人榜：仅学生账号，按信誉度降序取前 10。 */
    @Select("SELECT u.id AS userId, u.nickname AS name, u.credit_score AS score, u.avatar AS avatar "
            + "FROM sys_user u WHERE u.deleted = 0 AND UPPER(u.role) = 'STUDENT' "
            + "ORDER BY u.credit_score DESC, u.id ASC LIMIT 10")
    List<CreditRankingVO> selectUserRanking();

    /** 企业榜：按企业信誉度降序取前 10，companyId 为企业信息表主键。 */
    @Select("SELECT c.user_id AS userId, c.id AS companyId, c.company_name AS name, "
            + "c.credit_score AS score, c.logo AS avatar "
            + "FROM company_info c WHERE c.deleted = 0 "
            + "ORDER BY c.credit_score DESC, c.id ASC LIMIT 10")
    List<CreditRankingVO> selectCompanyRanking();

    /** 申诉通过：恢复个人信誉度（不超过满分 100）。 */
    @Update("UPDATE sys_user SET credit_score = LEAST(100, credit_score + #{amount}) "
            + "WHERE id = #{userId} AND deleted = 0")
    int restoreUserScore(@Param("userId") Long userId, @Param("amount") int amount);

    /** 申诉通过：恢复企业信誉度（不超过满分 100）。 */
    @Update("UPDATE company_info SET credit_score = LEAST(100, credit_score + #{amount}) "
            + "WHERE user_id = #{userId} AND deleted = 0")
    int restoreCompanyScore(@Param("userId") Long userId, @Param("amount") int amount);
}
