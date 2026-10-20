package com.jobsprout.interview.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.interview.dto.EvaluationDTO;
import com.jobsprout.interview.dto.InterviewDTO;
import com.jobsprout.interview.service.InterviewService;
import com.jobsprout.interview.vo.InterviewVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 企业面试接口，企业通过角色头管理面试安排。 */
@RestController
@RequestMapping("/api/company/interviews")
@RequiredArgsConstructor
public class CompanyInterviewController {
    private final InterviewService interviewService;

    @GetMapping
    public Result<Page<InterviewVO>> list(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                         @RequestHeader(value = "X-Role", required = false) String role,
                                         @RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "10") long size) {
        requireRole(role, "COMPANY");
        return Result.success(interviewService.getCompanyInterviews(requireUserId(userId), page, size));
    }

    @PostMapping
    public Result<InterviewVO> create(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                      @RequestHeader(value = "X-Role", required = false) String role,
                                      @Valid @RequestBody InterviewDTO request) {
        requireRole(role, "COMPANY");
        return Result.success(interviewService.createInterview(requireUserId(userId), request));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@RequestHeader(value = "X-User-Id", required = false) String userId,
                               @RequestHeader(value = "X-Role", required = false) String role,
                               @PathVariable Long id, @Valid @RequestBody InterviewDTO request) {
        requireRole(role, "COMPANY");
        interviewService.updateInterview(requireUserId(userId), id, request);
        return Result.success();
    }

    @PostMapping("/{id}/evaluation")
    public Result<Void> evaluate(@RequestHeader(value = "X-User-Id", required = false) String userId,
                               @RequestHeader(value = "X-Role", required = false) String role,
                               @PathVariable Long id, @Valid @RequestBody EvaluationDTO request) {
        requireRole(role, "COMPANY");
        interviewService.submitEvaluation(requireUserId(userId), id, request);
        return Result.success();
    }
    @DeleteMapping("/{id}")
    public Result<Void> cancel(@RequestHeader(value = "X-User-Id", required = false) String userId,
                               @RequestHeader(value = "X-Role", required = false) String role,
                               @PathVariable Long id) {
        requireRole(role, "COMPANY");
        interviewService.cancelInterview(requireUserId(userId), id);
        return Result.success();
    }

    private Long requireUserId(String value) {
        try {
            if (value == null || value.isBlank()) throw new NumberFormatException();
            return Long.valueOf(value);
        } catch (NumberFormatException ex) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
    }

    private void requireRole(String actual, String expected) {
        if (!expected.equalsIgnoreCase(actual)) throw new BusinessException(ResultCode.FORBIDDEN, "当前身份无权执行此操作");
    }
}
