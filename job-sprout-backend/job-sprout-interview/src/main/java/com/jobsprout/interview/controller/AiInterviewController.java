package com.jobsprout.interview.controller;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.interview.dto.AiInterviewStartDTO;
import com.jobsprout.interview.dto.AiInterviewSubmitDTO;
import com.jobsprout.interview.service.AiInterviewService;
import com.jobsprout.interview.vo.AiHistoryVO;
import com.jobsprout.interview.vo.AiInterviewDetailVO;
import com.jobsprout.interview.vo.AiReportVO;
import com.jobsprout.interview.vo.AiStartVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** AI 模拟面试接口，通过网关注入的用户头创建会话、提交作答与查询报告。 */
@RestController
@RequestMapping("/api/interviews/ai")
@RequiredArgsConstructor
public class AiInterviewController {
    private final AiInterviewService aiInterviewService;

    @PostMapping("/start")
    public Result<AiStartVO> start(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                   @Valid @RequestBody AiInterviewStartDTO request) {
        return Result.success(aiInterviewService.start(requireUserId(userId), request));
    }

    @PostMapping("/{id}/submit")
    public Result<AiReportVO> submit(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                     @PathVariable Long id,
                                     @Valid @RequestBody AiInterviewSubmitDTO request) {
        return Result.success(aiInterviewService.submit(requireUserId(userId), id, request));
    }

    @GetMapping("/history")
    public Result<List<AiHistoryVO>> history(@RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(aiInterviewService.history(requireUserId(userId)));
    }

    @GetMapping("/{id}")
    public Result<AiInterviewDetailVO> detail(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                              @PathVariable Long id) {
        return Result.success(aiInterviewService.detail(requireUserId(userId), id));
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
