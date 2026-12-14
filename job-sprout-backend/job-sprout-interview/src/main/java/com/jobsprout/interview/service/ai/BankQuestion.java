package com.jobsprout.interview.service.ai;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

/** 内置题库中的一道题，keywords 同时用于职位匹配与回答评分。 */
@Data
@AllArgsConstructor
public class BankQuestion {
    /** JAVA / FRONTEND / DATABASE / ALGORITHM / PROJECT / HR。 */
    private String type;
    /** 展示给用户的分类，如 Java基础。 */
    private String category;
    private String question;
    private String hint;
    private List<String> keywords;
}
