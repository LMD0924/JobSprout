package com.jobsprout.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** user_skill 表实体：用户结构化技能标签，唯一键 user_id + skill_name。 */
@Data
@TableName("user_skill")
public class UserSkill {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String skillName;
    /** 熟练度 1-5。 */
    private Integer level;
    private String category;
    private LocalDateTime createTime;
}
