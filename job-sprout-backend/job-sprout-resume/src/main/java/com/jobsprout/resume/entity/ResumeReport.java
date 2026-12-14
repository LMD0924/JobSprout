package com.jobsprout.resume.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** resume_report 表实体：AI 简历诊断报告（规则引擎生成）。 */
@Data
@TableName("resume_report")
public class ResumeReport {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long resumeId;
    private String targetJob;
    /** 综合总分，0-100。 */
    private Integer score;
    /** 各维度评分的 JSON 文本。 */
    private String dimensions;
    private String strengths;
    private String weaknesses;
    private String suggestions;
    private LocalDateTime createTime;
}
