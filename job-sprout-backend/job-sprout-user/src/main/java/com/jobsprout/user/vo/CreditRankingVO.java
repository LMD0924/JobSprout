package com.jobsprout.user.vo;

import lombok.Data;

/** 信誉度排行榜条目。个人榜填 userId，企业榜同时填 companyId。 */
@Data
public class CreditRankingVO {
    private Integer rank;
    private Long userId;
    private Long companyId;
    private String name;
    private Integer score;
    private String avatar;
}
