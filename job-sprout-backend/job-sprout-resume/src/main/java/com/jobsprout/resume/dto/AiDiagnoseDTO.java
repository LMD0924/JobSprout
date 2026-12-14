package com.jobsprout.resume.dto;

import lombok.Data;

/** AI 简历诊断请求；resumeId 为空时诊断默认简历。 */
@Data
public class AiDiagnoseDTO {
    private Long resumeId;
    /** 目标岗位，用于生成更有针对性的建议。 */
    private String targetJob;
}
