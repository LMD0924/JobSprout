package com.jobsprout.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** interview 面试实体。 */
@Data
@TableName("interview")
public class Interview {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long jobId;
    private Long companyId;
    private Long studentUserId;
    private Long applyId;
    private LocalDateTime interviewTime;
    private String location;
    private String type;
    private Integer status;
    private String remark;
    private Integer rating;
    private String evalResult;
    private String strengths;
    private String weaknesses;
    private String suggestion;
    private LocalDateTime evalTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
