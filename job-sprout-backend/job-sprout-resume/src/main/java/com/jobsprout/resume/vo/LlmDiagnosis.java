package com.jobsprout.resume.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.Map;

/** 大模型输出的简历诊断结果：只给维度分与文本，总分仍由系统按固定权重计算。 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LlmDiagnosis {

    private Map<String, Integer> dimensions;
    private String strengths;
    private String weaknesses;
    private String suggestions;
    private String overallComment;
}
