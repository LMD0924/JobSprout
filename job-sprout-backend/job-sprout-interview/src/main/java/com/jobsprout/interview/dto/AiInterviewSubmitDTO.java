package com.jobsprout.interview.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/** 提交 AI 模拟面试回答请求。 */
@Data
public class AiInterviewSubmitDTO {
    @Valid
    @NotEmpty(message = "回答列表不能为空")
    private List<AnswerItem> answers;

    /** 单题回答。 */
    @Data
    public static class AnswerItem {
        @NotBlank(message = "题目 ID 不能为空")
        private String questionId;
        @Size(max = 5000, message = "单题回答不能超过 5000 个字符")
        private String answer;
    }
}
