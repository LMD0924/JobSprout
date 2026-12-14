package com.jobsprout.resume.controller;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.resume.dto.UserSkillsDTO;
import com.jobsprout.resume.service.MatchService;
import com.jobsprout.resume.vo.UserSkillVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户技能标签接口。
 *
 * <p>网关注意：现有 /api/user/** 指向 job-sprout-user，必须在本项目的路由之前新增更具体的路由，
 * 否则请求会被转发到 user 模块：
 * <pre>
 * - id: user-skill-service
 *   uri: lb://job-sprout-resume
 *   predicates: [Path=/api/user/skills]
 * </pre>
 */
@RestController
@RequestMapping("/api/user/skills")
@RequiredArgsConstructor
public class UserSkillController {
    private final MatchService matchService;

    /** 按 user_id 先删后插，保存全部技能。 */
    @PostMapping
    public Result<Void> save(@RequestHeader(value = "X-User-Id", required = false) String userId,
                             @Valid @RequestBody UserSkillsDTO request) {
        matchService.saveSkills(requireUserId(userId), request);
        return Result.success();
    }

    /** 当前用户技能列表。 */
    @GetMapping
    public Result<List<UserSkillVO>> list(@RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(matchService.listSkills(requireUserId(userId)));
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
