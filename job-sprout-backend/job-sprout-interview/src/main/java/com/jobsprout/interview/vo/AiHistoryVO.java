package com.jobsprout.interview.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** AI 模拟面试历史记录展示信息。 */
@Data
public class AiHistoryVO {
    private Long sessionId;
    private String jobTitle;
    private String direction;
    private Integer totalScore;
    /** 0=进行中 1=已完成。 */
    private Integer status;
    private LocalDateTime createTime;
}
