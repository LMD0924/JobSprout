package com.jobsprout.resume.vo;

import lombok.Data;

/** 用户技能标签展示对象。 */
@Data
public class UserSkillVO {
    private Long id;
    private String name;
    private Integer level;
    private String category;
}
