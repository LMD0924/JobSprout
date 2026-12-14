package com.jobsprout.interview.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/** interview_experience 面经实体。 */
@Data
@TableName("interview_experience")
public class InterviewExperience {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String companyName;
    private String jobTitle;
    private String experienceContent;
    private Integer rating;
    private String tags;
    /** 1=匿名发布。 */
    private Integer isAnonymous;
    private Integer likeCount;
    private Integer commentCount;
    private Integer viewCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
