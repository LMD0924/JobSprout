package com.jobsprout.interview.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** AI 面试题目展示信息。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiQuestionVO {
    private String id;
    private String question;
    private String category;
    private String hint;
}
