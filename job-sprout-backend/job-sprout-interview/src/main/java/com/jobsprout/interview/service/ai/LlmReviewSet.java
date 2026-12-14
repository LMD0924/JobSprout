package com.jobsprout.interview.service.ai;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 大模型生成的逐题点评与整体报告建议。 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LlmReviewSet {

    private List<Item> reviews = new ArrayList<>();
    private List<String> strengths = new ArrayList<>();
    private List<String> suggestions = new ArrayList<>();
    private String summary;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Item {
        private String questionId;
        private Integer score;
        private String comment;
    }
}
