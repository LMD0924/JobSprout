package com.jobsprout.resume.service;

import com.jobsprout.resume.dto.AiDiagnoseDTO;
import com.jobsprout.resume.vo.ResumeReportVO;

import java.util.List;

/** AI 简历诊断（本地规则引擎，无需调用大模型）。 */
public interface AiResumeService {
    ResumeReportVO diagnose(Long userId, AiDiagnoseDTO request);
    List<ResumeReportVO> history(Long userId);
    ResumeReportVO detail(Long userId, Long id);
}
