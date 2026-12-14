package com.jobsprout.interview.vo;

import lombok.Data;

/** 面经点赞/取消点赞结果。 */
@Data
public class LikeResultVO {
    private Boolean liked;
    private Integer likeCount;
}
