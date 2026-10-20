package com.jobsprout.interview.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.interview.dto.EvaluationDTO;
import com.jobsprout.interview.dto.InterviewDTO;
import com.jobsprout.interview.vo.InterviewVO;

public interface InterviewService {
    Page<InterviewVO> getStudentInterviews(Long studentUserId, long pageNum, long pageSize);
    InterviewVO getInterviewDetail(Long studentUserId, Long id);
    Page<InterviewVO> getCompanyInterviews(Long companyUserId, long pageNum, long pageSize);
    InterviewVO createInterview(Long companyUserId, InterviewDTO request);
    void updateInterview(Long companyUserId, Long id, InterviewDTO request);
    void cancelInterview(Long companyUserId, Long id);
    void submitEvaluation(Long companyUserId, Long id, EvaluationDTO request);
}
