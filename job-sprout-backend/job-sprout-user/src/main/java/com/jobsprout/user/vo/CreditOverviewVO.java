package com.jobsprout.user.vo;

import lombok.Data;

import java.util.List;

/** 当前用户信誉度概览。 */
@Data
public class CreditOverviewVO {
    /** 当前信誉度。 */
    private Integer score;
    /** 等级名：卓越 / 优秀 / 良好 / 需改进。 */
    private String level;
    /** 等级图标标识：gold / silver / bronze / warning。 */
    private String levelIcon;
    /** 升到下一等级所需分数；已达最高等级时为 null。 */
    private Integer nextLevelScore;
    /** 最近的变更记录。 */
    private List<CreditRecordVO> records;
}
