package com.jobsprout.job.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** job 表实体。 */
@Data
@TableName("job")
public class JobEntity {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long companyId;
    private String title;
    private String description;
    private String responsibilities;
    private String requirements;
    private String bonus;
    private String salary;
    private Integer salaryMin;
    private Integer salaryMax;
    private String location;
    private String city;
    private String education;
    private String experience;
    private String type;
    private String nature;
    private String tags;
    private Integer hiringCount;
    private Integer status;
    private Integer auditStatus;
    private String auditRemark;
    private Integer hot;
    private String color;
    private LocalDateTime publishTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
