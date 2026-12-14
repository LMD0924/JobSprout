package com.jobsprout.user.vo;

import lombok.Data;

import java.util.List;

/** 信誉度排行榜：个人榜与企业榜。 */
@Data
public class CreditRankingResultVO {
    private List<CreditRankingVO> userRanking;
    private List<CreditRankingVO> companyRanking;
}
