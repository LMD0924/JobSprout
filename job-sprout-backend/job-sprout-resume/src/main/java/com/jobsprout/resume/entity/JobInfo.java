package com.jobsprout.resume.entity;

import lombok.Data;

/**
 * job 表的轻量投影，仅用于人岗匹配时读取标题/描述/要求/标签等文本。
 * 不是完整职位实体，故不加 @TableName，全部通过 Mapper 的 @Select 映射。
 */
@Data
public class JobInfo {
    private Long id;
    private Long companyId;
    private String title;
    private String description;
    private String responsibilities;
    private String requirements;
    private String tags;
    private String salary;
    private Integer hot;
}
