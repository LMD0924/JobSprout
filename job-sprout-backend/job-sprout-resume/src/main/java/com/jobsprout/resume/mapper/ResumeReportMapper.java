package com.jobsprout.resume.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.resume.entity.ResumeReport;
import org.apache.ibatis.annotations.Mapper;

/** AI 简历诊断报告数据访问层。 */
@Mapper
public interface ResumeReportMapper extends BaseMapper<ResumeReport> {
}
