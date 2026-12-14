package com.jobsprout.interview.service;

import com.jobsprout.interview.dto.AiInterviewStartDTO;
import com.jobsprout.interview.dto.AiInterviewSubmitDTO;
import com.jobsprout.interview.vo.AiHistoryVO;
import com.jobsprout.interview.vo.AiInterviewDetailVO;
import com.jobsprout.interview.vo.AiReportVO;
import com.jobsprout.interview.vo.AiStartVO;

import java.util.List;

/** AI 模拟面试业务。 */
public interface AiInterviewService {
    AiStartVO start(Long userId, AiInterviewStartDTO request);
    AiReportVO submit(Long userId, Long id, AiInterviewSubmitDTO request);
    List<AiHistoryVO> history(Long userId);
    AiInterviewDetailVO detail(Long userId, Long id);
}
