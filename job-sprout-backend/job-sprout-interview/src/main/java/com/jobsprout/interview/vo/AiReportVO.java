package com.jobsprout.interview.vo;

import lombok.Data;

import java.util.List;

/** AI 模拟面试点评报告。 */
@Data
public class AiReportVO {
    private Long sessionId;
    private String jobTitle;
    private String direction;
    private Integer totalScore;
    /** 总体评价。 */
    private String summary;
    /** 优点。 */
    private List<String> strengths;
    /** 改进建议。 */
    private List<String> suggestions;
    /** 逐题点评。 */
    private List<AiAnswerVO> reviews;
}
