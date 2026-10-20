package com.jobsprout.interview.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.interview.service.InterviewService;
import com.jobsprout.interview.vo.InterviewVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 学生面试接口，通过网关注入的用户头访问面试列表与详情。 */
@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
public class InterviewController {
    private final InterviewService interviewService;

    @GetMapping
    public Result<Page<InterviewVO>> list(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                         @RequestHeader(value = "X-Role", required = false) String role,
                                         @RequestParam(defaultValue = "1") long page,
                                         @RequestParam(defaultValue = "10") long size) {
        requireRole(role, "STUDENT");
        return Result.success(interviewService.getStudentInterviews(requireUserId(userId), page, size));
    }

    @GetMapping("/{id}")
    public Result<InterviewVO> detail(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                      @RequestHeader(value = "X-Role", required = false) String role,
                                      @PathVariable Long id) {
        requireRole(role, "STUDENT");
        return Result.success(interviewService.getInterviewDetail(requireUserId(userId), id));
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
