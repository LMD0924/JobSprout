package com.jobsprout.interview.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** AI 模拟面试详情，包含题目、作答与报告。 */
@Data
public class AiInterviewDetailVO {
    private Long sessionId;
    private String jobTitle;
    private String companyName;
    private String direction;
    /** 0=进行中 1=已完成。 */
    private Integer status;
    private Integer totalScore;
    private LocalDateTime createTime;
    private List<AiQuestionVO> questions;
    private List<AiAnswerVO> answers;
    /** 未提交时为空。 */
    private AiReportVO report;
}
