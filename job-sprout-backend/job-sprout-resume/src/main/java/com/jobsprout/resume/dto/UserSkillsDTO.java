package com.jobsprout.resume.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/** 批量保存用户技能的请求参数。 */
@Data
public class UserSkillsDTO {
    @NotNull(message = "skills 不能为空")
    private List<SkillDTO> skills;
}
