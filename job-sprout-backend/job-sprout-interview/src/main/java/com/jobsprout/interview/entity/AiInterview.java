package com.jobsprout.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** ai_interview AI 模拟面试会话实体。 */
@Data
@TableName("ai_interview")
public class AiInterview {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String jobTitle;
    private String companyName;
    private String direction;
    /** 题目 JSON 数组文本。 */
    private String questions;
    /** 回答 JSON 数组文本。 */
    private String answers;
    private Integer totalScore;
    /** 点评报告 JSON 文本。 */
    private String report;
    /** 0=进行中 1=已完成。 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
