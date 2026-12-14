package com.jobsprout.resume.vo;

import lombok.Data;

import java.util.List;

/** 人岗匹配结果，供职位列表角标与详情页展示。 */
@Data
public class MatchResultVO {
    private Long jobId;
    private String jobTitle;
    /** 综合匹配度 0-100。 */
    private Integer score;
    /** 用户已具备且岗位要求的技能。 */
    private List<String> matchedSkills;
    /** 岗位要求但用户简历/技能标签中未体现的技能。 */
    private List<String> missingSkills;
    /** 针对该岗位的具体改进建议。 */
    private String suggestion;
}
