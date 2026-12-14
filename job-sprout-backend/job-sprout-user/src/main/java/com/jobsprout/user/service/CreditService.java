package com.jobsprout.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.user.dto.CreditAppealDTO;
import com.jobsprout.user.dto.HandleAppealDTO;
import com.jobsprout.user.vo.CreditOverviewVO;
import com.jobsprout.user.vo.CreditRankingResultVO;
import com.jobsprout.user.vo.CreditRecordVO;

/** 信誉度查询、变更记录、申诉与排行榜。 */
public interface CreditService {
    CreditOverviewVO getOverview(Long userId);

    Page<CreditRecordVO> getRecords(Long userId, long pageNum, long pageSize);

    void appeal(Long userId, CreditAppealDTO request);

    CreditRankingResultVO getRanking();

    /** 管理员处理申诉；approve=true 时撤销扣分。 */
    void handleAppeal(Long recordId, HandleAppealDTO request);
}
