package com.jobsprout.resume.dto;

import lombok.Data;

/** 单条用户技能提交项。 */
@Data
public class SkillDTO {
    private String name;
    /** 熟练度 1-5，缺省为 3。 */
    private Integer level;
    private String category;
}
