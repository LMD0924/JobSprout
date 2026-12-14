package com.jobsprout.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** experience_comment 面经评论实体。 */
@Data
@TableName("experience_comment")
public class ExperienceComment {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long experienceId;
    private Long userId;
    private String content;
    private LocalDateTime createTime;
    @TableLogic
    private Integer deleted;
}
