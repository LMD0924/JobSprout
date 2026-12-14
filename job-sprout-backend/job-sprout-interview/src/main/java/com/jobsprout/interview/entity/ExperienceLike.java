package com.jobsprout.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** experience_like 面经点赞实体。 */
@Data
@TableName("experience_like")
public class ExperienceLike {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long experienceId;
    private Long userId;
    private LocalDateTime createTime;
}
