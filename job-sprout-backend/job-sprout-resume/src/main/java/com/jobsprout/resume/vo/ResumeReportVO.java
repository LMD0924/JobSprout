package com.jobsprout.resume.vo;

import com.jobsprout.resume.entity.ResumeReport;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/** AI 简历诊断报告展示对象；dimensions 以结构化 JSON 对象返回。 */
@Data
public class ResumeReportVO {
    private Long id;
    private Long userId;
    private Long resumeId;
    private String targetJob;
    private Integer score;
    private Map<String, Integer> dimensions;
    private String strengths;
    private String weaknesses;
    private String suggestions;
    private LocalDateTime createTime;

    public static ResumeReportVO from(ResumeReport source, Map<String, Integer> dimensions) {
        if (source == null) return null;
        ResumeReportVO target = new ResumeReportVO();
        target.id = source.getId(); target.userId = source.getUserId(); target.resumeId = source.getResumeId();
        target.targetJob = source.getTargetJob(); target.score = source.getScore(); target.dimensions = dimensions;
        target.strengths = source.getStrengths(); target.weaknesses = source.getWeaknesses();
        target.suggestions = source.getSuggestions(); target.createTime = source.getCreateTime();
        return target;
    }
}
