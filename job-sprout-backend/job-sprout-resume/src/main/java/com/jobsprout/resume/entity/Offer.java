package com.jobsprout.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** offer 表实体：企业发放给学生、学生可接受或拒绝的录用通知。 */
@Data
@TableName("offer")
public class Offer {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /** 关联 job_apply.id，允许企业不经过投递直接发放。 */
    private Long applyId;
    private Long jobId;
    private Long companyId;
    private Long studentUserId;
    private String position;
    private String salary;
    private LocalDate onboardDate;
    private LocalDate deadline;
    /** 0=待接受 1=已接受 2=已拒绝 3=已过期。 */
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
