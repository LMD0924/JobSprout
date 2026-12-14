package com.jobsprout.interview.vo;

import lombok.Data;

import java.util.List;

/** 开始 AI 模拟面试返回结果。 */
@Data
public class AiStartVO {
    private Long sessionId;
    private List<AiQuestionVO> questions;
}
