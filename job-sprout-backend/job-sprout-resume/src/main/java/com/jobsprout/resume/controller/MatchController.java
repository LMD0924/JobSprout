package com.jobsprout.resume.controller;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.resume.service.MatchService;
import com.jobsprout.resume.vo.MatchResultVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 人岗匹配接口。
 *
 * <p>网关需新增以下路由（resume 模块当前只配置了 /api/resume/**、/api/apply/**、/api/applications/**）：
 * <pre>
 * - id: match-service
 *   uri: lb://job-sprout-resume
 *   predicates: [Path=/api/match/**]
 * </pre>
 */
@RestController
@RequestMapping("/api/match")
@RequiredArgsConstructor
public class MatchController {
    private final MatchService matchService;

    /** 当前用户对指定职位的匹配度。 */
    @GetMapping("/job/{jobId}")
    public Result<MatchResultVO> job(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                     @PathVariable Long jobId) {
        return Result.success(matchService.matchJob(requireUserId(userId), jobId));
    }

    /** 推荐职位的匹配度 Top 10，用于职位列表显示匹配度角标。 */
    @GetMapping("/jobs")
    public Result<List<MatchResultVO>> jobs(@RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(matchService.matchJobs(requireUserId(userId)));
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
