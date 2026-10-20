package com.jobsprout.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jobsprout.admin.entity.OperationLog;
import org.apache.ibatis.annotations.*;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
    @Select("SELECT username FROM sys_user WHERE id = #{id} AND deleted = 0")
    String findUsername(@Param("id") Long id);
}
