package com.jobsprout.interview.service.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 大模型生成的面试题集合（JSON 输出顶层必须是对象，不能是数组）。 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LlmQuestionSet {

    private List<Item> questions = new ArrayList<>();

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Item {
        private String question;
        private String category;
        private String hint;
    }
}
