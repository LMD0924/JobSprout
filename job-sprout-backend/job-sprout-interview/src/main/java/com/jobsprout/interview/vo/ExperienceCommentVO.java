package com.jobsprout.interview.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 面经评论及评论人展示信息。 */
@Data
public class ExperienceCommentVO {
    private Long id;
    private Long experienceId;
    private Long userId;
    private String content;
    private LocalDateTime createTime;
    private String username;
    private String avatar;
}
