package com.jobsprout.resume.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.resume.entity.Offer;
import com.jobsprout.resume.vo.OfferVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/** Offer 数据访问层，展示字段通过 JOIN job / company_info 补齐。 */
@Mapper
public interface OfferMapper extends BaseMapper<Offer> {

    String DETAIL_COLUMNS = "o.id, o.apply_id AS applyId, o.job_id AS jobId, o.company_id AS companyId, "
            + "o.student_user_id AS studentUserId, o.position, o.salary, o.onboard_date AS onboardDate, "
            + "o.deadline, o.status, o.remark, o.create_time AS createTime, o.update_time AS updateTime, "
            + "j.title AS jobTitle, ci.company_name AS companyName, ci.user_id AS companyUserId ";

    String DETAIL_FROM = "FROM offer o LEFT JOIN job j ON j.id = o.job_id "
            + "LEFT JOIN company_info ci ON ci.id = o.company_id ";

    @Select("SELECT " + DETAIL_COLUMNS + DETAIL_FROM
            + "WHERE o.student_user_id = #{userId} AND o.deleted = 0 ORDER BY o.create_time DESC")
    List<OfferVO> selectMine(@Param("userId") Long userId);

    @Select("SELECT " + DETAIL_COLUMNS + DETAIL_FROM
            + "WHERE o.company_id = #{companyId} AND o.deleted = 0 ORDER BY o.create_time DESC")
    List<OfferVO> selectByCompany(@Param("companyId") Long companyId);

    @Select("SELECT " + DETAIL_COLUMNS + DETAIL_FROM
            + "WHERE o.id = #{id} AND o.deleted = 0")
    OfferVO selectDetailById(@Param("id") Long id);

    /** 按企业账号 user_id 查企业档案 id。 */
    @Select("SELECT id FROM company_info WHERE user_id = #{userId} AND deleted = 0 LIMIT 1")
    Long selectCompanyIdByUserId(@Param("userId") Long userId);
}
