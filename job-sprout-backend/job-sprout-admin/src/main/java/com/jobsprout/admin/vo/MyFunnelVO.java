package com.jobsprout.admin.vo;

import lombok.Data;

/** 个人求职漏斗：投出简历 -> 被查看 -> 面试邀请 -> 参加面试 -> 收到 Offer。 */
@Data
public class MyFunnelVO {

    private long applied;

    private long viewed;

    private long interviewInvited;

    private long interviewed;

    private long offerReceived;
}
