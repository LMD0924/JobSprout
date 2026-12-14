package com.jobsprout.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.user.dto.CreditAppealDTO;
import com.jobsprout.user.dto.HandleAppealDTO;
import com.jobsprout.user.entity.CreditRecord;
import com.jobsprout.user.entity.UserEntity;
import com.jobsprout.user.mapper.CreditMapper;
import com.jobsprout.user.mapper.UserMapper;
import com.jobsprout.user.service.CreditService;
import com.jobsprout.user.vo.CreditOverviewVO;
import com.jobsprout.user.vo.CreditRankingResultVO;
import com.jobsprout.user.vo.CreditRankingVO;
import com.jobsprout.user.vo.CreditRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** 信誉度业务实现。 */
@Service
@RequiredArgsConstructor
public class CreditServiceImpl implements CreditService {
    private final UserMapper userMapper;
    private final CreditMapper creditMapper;

    @Override
    public CreditOverviewVO getOverview(Long userId) {
        UserEntity user = requireUser(userId);
        CreditOverviewVO vo = new CreditOverviewVO();
        int score = user.getCreditScore() == null ? 100 : user.getCreditScore();
        vo.setScore(score);
        if (score >= 90) {
            vo.setLevel("卓越");
            vo.setLevelIcon("gold");
            vo.setNextLevelScore(null);
        } else if (score >= 75) {
            vo.setLevel("优秀");
            vo.setLevelIcon("silver");
            vo.setNextLevelScore(90);
        } else if (score >= 60) {
            vo.setLevel("良好");
            vo.setLevelIcon("bronze");
            vo.setNextLevelScore(75);
        } else {
            vo.setLevel("需改进");
            vo.setLevelIcon("warning");
            vo.setNextLevelScore(60);
        }
        vo.setRecords(toRecordPage(userId, 1, 5).getRecords());
        return vo;
    }

    @Override
    public Page<CreditRecordVO> getRecords(Long userId, long pageNum, long pageSize) {
        return toRecordPage(userId, pageNum, pageSize);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void appeal(Long userId, CreditAppealDTO request) {
        CreditRecord record = creditMapper.selectById(request.getRecordId());
        if (record == null) throw new BusinessException(ResultCode.NOT_FOUND, "记录不存在");
        if (!userId.equals(record.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能申诉自己的记录");
        }
        int status = record.getAppealStatus() == null ? 0 : record.getAppealStatus();
        if (status != 0) throw new BusinessException(ResultCode.BAD_REQUEST, "该记录已申诉或已处理");
        record.setAppealStatus(1);
        record.setAppealReason(request.getReason());
        creditMapper.updateById(record);
    }

    @Override
    public CreditRankingResultVO getRanking() {
        List<CreditRankingVO> userRanking = creditMapper.selectUserRanking();
        List<CreditRankingVO> companyRanking = creditMapper.selectCompanyRanking();
        rank(userRanking);
        rank(companyRanking);
        CreditRankingResultVO result = new CreditRankingResultVO();
        result.setUserRanking(userRanking);
        result.setCompanyRanking(companyRanking);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAppeal(Long recordId, HandleAppealDTO request) {
        CreditRecord record = creditMapper.selectById(recordId);
        if (record == null) throw new BusinessException(ResultCode.NOT_FOUND, "申诉记录不存在");
        int status = record.getAppealStatus() == null ? 0 : record.getAppealStatus();
        if (status != 1) throw new BusinessException(ResultCode.BAD_REQUEST, "该记录不在待审核状态");

        if (Boolean.TRUE.equals(request.getApprove())) {
            int amount = record.getChangeValue() == null ? 0 : Math.abs(record.getChangeValue());
            if (amount > 0 && record.getUserId() != null) {
                if ("company".equalsIgnoreCase(record.getTargetType())) {
                    creditMapper.restoreCompanyScore(record.getUserId(), amount);
                } else {
                    creditMapper.restoreUserScore(record.getUserId(), amount);
                }
            }
            record.setAppealStatus(2);
        } else {
            record.setAppealStatus(3);
        }
        record.setHandleRemark(request.getRemark());
        record.setHandleTime(LocalDateTime.now());
        creditMapper.updateById(record);
    }

    private UserEntity requireUser(Long userId) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        return user;
    }

    private Page<CreditRecordVO> toRecordPage(Long userId, long pageNum, long pageSize) {
        LambdaQueryWrapper<CreditRecord> wrapper = new LambdaQueryWrapper<CreditRecord>()
                .eq(CreditRecord::getUserId, userId)
                .orderByDesc(CreditRecord::getCreateTime)
                .orderByDesc(CreditRecord::getId);
        Page<CreditRecord> page = creditMapper.selectPage(
                new Page<>(pageNum < 1 ? 1 : pageNum, pageSize < 1 ? 10 : Math.min(pageSize, 100)), wrapper);
        Page<CreditRecordVO> result = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        result.setRecords(page.getRecords().stream().map(this::toRecordVO).toList());
        return result;
    }

    private CreditRecordVO toRecordVO(CreditRecord record) {
        CreditRecordVO vo = new CreditRecordVO();
        vo.setId(record.getId());
        vo.setUserId(record.getUserId());
        vo.setTargetType(record.getTargetType());
        vo.setTargetId(record.getTargetId());
        vo.setChangeValue(record.getChangeValue());
        vo.setBalanceAfter(record.getBalanceAfter());
        vo.setReason(record.getReason());
        vo.setSource(record.getSource());
        vo.setAppealStatus(record.getAppealStatus());
        vo.setAppealReason(record.getAppealReason());
        vo.setHandleRemark(record.getHandleRemark());
        vo.setCreateTime(record.getCreateTime());
        vo.setHandleTime(record.getHandleTime());
        return vo;
    }

    private void rank(List<CreditRankingVO> list) {
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setRank(i + 1);
        }
    }
}
