package com.jobsprout.interview.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.interview.entity.AiInterview;
import org.apache.ibatis.annotations.Mapper;

/** AI 模拟面试会话数据访问层。 */
@Mapper
public interface AiInterviewMapper extends BaseMapper<AiInterview> {
}
