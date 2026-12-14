package com.jobsprout.interview.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** AI 面试单题作答与点评。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiAnswerVO {
    private String questionId;
    private String question;
    private String category;
    private String answer;
    private Integer score;
    private String comment;
}
