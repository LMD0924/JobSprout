package com.jobsprout.resume.controller;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.resume.dto.AiDiagnoseDTO;
import com.jobsprout.resume.service.AiResumeService;
import com.jobsprout.resume.vo.ResumeReportVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI 简历诊断接口，使用本地规则引擎评分（不依赖大模型）。
 * 该路径位于现有网关路由 /api/resume/** 之内，无需新增网关配置。
 */
@RestController
@RequestMapping("/api/resume/ai")
@RequiredArgsConstructor
public class AiResumeController {
    private final AiResumeService aiResumeService;

    /** 生成诊断报告并落库。 */
    @PostMapping("/diagnose")
    public Result<ResumeReportVO> diagnose(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                           @RequestBody(required = false) AiDiagnoseDTO request) {
        AiDiagnoseDTO payload = request == null ? new AiDiagnoseDTO() : request;
        return Result.success(aiResumeService.diagnose(requireUserId(userId), payload));
    }

    /** 当前用户的诊断历史。 */
    @GetMapping("/history")
    public Result<List<ResumeReportVO>> history(@RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(aiResumeService.history(requireUserId(userId)));
    }

    /** 报告详情。 */
    @GetMapping("/{id}")
    public Result<ResumeReportVO> detail(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                         @PathVariable Long id) {
        return Result.success(aiResumeService.detail(requireUserId(userId), id));
    }

    private Long requireUserId(String value) {
        try {
            if (value == null || value.isBlank()) throw new NumberFormatException();
            return Long.valueOf(value);
        } catch (NumberFormatException ex) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
    }
}
