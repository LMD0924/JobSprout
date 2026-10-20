package com.jobsprout.interview.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.interview.dto.EvaluationDTO;
import com.jobsprout.interview.dto.InterviewDTO;
import com.jobsprout.interview.entity.Interview;
import com.jobsprout.interview.mapper.InterviewMapper;
import com.jobsprout.interview.service.InterviewService;
import com.jobsprout.interview.vo.InterviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import org.springframework.transaction.annotation.Transactional;

/** 面试业务，所有权校验在服务层完成，避免只依赖前端权限控制。 */
@Service
@RequiredArgsConstructor
public class InterviewServiceImpl implements InterviewService {
    private final InterviewMapper interviewMapper;

    @Override
    public Page<InterviewVO> getStudentInterviews(Long studentUserId, long pageNum, long pageSize) {
        return interviewMapper.selectStudentPage(new Page<>(safePage(pageNum), safeSize(pageSize)), studentUserId);
    }

    @Override
    public InterviewVO getInterviewDetail(Long studentUserId, Long id) {
        InterviewVO vo = interviewMapper.selectDetailById(id);
        if (vo == null) throw new BusinessException(ResultCode.NOT_FOUND, "面试记录不存在");
        if (!studentUserId.equals(vo.getStudentUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权查看该面试记录");
        }
        return vo;
    }

    @Override
    public Page<InterviewVO> getCompanyInterviews(Long companyUserId, long pageNum, long pageSize) {
        return interviewMapper.selectCompanyPage(new Page<>(safePage(pageNum), safeSize(pageSize)), companyUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InterviewVO createInterview(Long companyUserId, InterviewDTO request) {
        if (!companyUserId.equals(interviewMapper.selectJobCompanyUserId(request.getJobId()))) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权为该职位创建面试");
        }
        Long companyId = interviewMapper.selectJobCompanyId(request.getJobId());
        if (companyId == null) throw new BusinessException(ResultCode.NOT_FOUND, "职位不存在或已下架");
        Interview interview = new Interview();
        interview.setJobId(request.getJobId());
        interview.setCompanyId(companyId);
        interview.setStudentUserId(request.getStudentUserId());
        interview.setApplyId(request.getApplyId());
        interview.setInterviewTime(request.getInterviewTime());
        interview.setLocation(request.getLocation());
        interview.setType(request.getType());
        interview.setRemark(request.getRemark());
        interview.setStatus(0);
        interview.setDeleted(0);
        if (interviewMapper.insert(interview) != 1) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR, "创建面试失败");
        }
        return interviewMapper.selectDetailById(interview.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateInterview(Long companyUserId, Long id, InterviewDTO request) {
        if (!companyUserId.equals(interviewMapper.selectInterviewCompanyUserId(id))) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权修改该面试记录");
        }
        Interview interview = interviewMapper.selectById(id);
        if (interview == null) throw new BusinessException(ResultCode.NOT_FOUND, "面试记录不存在");
        interview.setInterviewTime(request.getInterviewTime());
        interview.setLocation(request.getLocation());
        interview.setType(request.getType());
        interview.setRemark(request.getRemark());
        interviewMapper.updateById(interview);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelInterview(Long companyUserId, Long id) {
        if (!companyUserId.equals(interviewMapper.selectInterviewCompanyUserId(id))) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权取消该面试记录");
        }
        Interview interview = interviewMapper.selectById(id);
        if (interview == null) throw new BusinessException(ResultCode.NOT_FOUND, "面试记录不存在");
        if (Integer.valueOf(3).equals(interview.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "该面试已取消");
        }
        interview.setStatus(3);
        interviewMapper.updateById(interview);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitEvaluation(Long companyUserId, Long id, EvaluationDTO request) {
        if (!companyUserId.equals(interviewMapper.selectInterviewCompanyUserId(id))) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权评价该面试");
        }
        Interview interview = interviewMapper.selectById(id);
        if (interview == null) throw new BusinessException(ResultCode.NOT_FOUND, "面试记录不存在");
        if (Integer.valueOf(3).equals(interview.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "面试已取消，无法评价");
        }
        interview.setRating(request.getRating());
        interview.setEvalResult(request.getResult());
        interview.setStrengths(request.getStrengths());
        interview.setWeaknesses(request.getWeaknesses());
        interview.setSuggestion(request.getSuggestion());
        interview.setEvalTime(LocalDateTime.now());
        interview.setStatus(2);
        interviewMapper.updateById(interview);
        if (interview.getApplyId() != null) {
            if ("pass".equals(request.getResult())) {
                interviewMapper.updateApplyStatus(interview.getApplyId(), 4);
            } else if ("fail".equals(request.getResult())) {
                interviewMapper.updateApplyStatus(interview.getApplyId(), 3);
            }
        }
    }
    private long safePage(long value) { return value < 1 ? 1 : value; }
    private long safeSize(long value) { return value < 1 ? 10 : Math.min(value, 1000); }
}
