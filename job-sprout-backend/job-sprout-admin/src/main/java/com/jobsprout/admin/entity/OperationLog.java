package com.jobsprout.admin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** 对应 operation_log 现有表结构；只记录业务摘要，不记录密码或令牌。 */
@Data
@TableName("operation_log")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long operatorId;
    private String operatorName;

    /** 操作人角色，对应 role，而非重复的 operator_role 列。 */
    private String role;

    /** 功能模块，例如用户、职位、企业。 */
    private String module;

    /** 操作名称，例如审核企业。 */
    private String operation;

    private String requestMethod;
    private String requestUrl;

    /** 目标 ID 和受控业务摘要，不保存原始请求体。 */
    private String requestParam;

    private String ip;
    private Integer status;
    private String errorMsg;
    private Long costTime;
    private LocalDateTime createTime;

}
