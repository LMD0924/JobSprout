package com.jobsprout.interview.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.interview.dto.ExperienceDTO;
import com.jobsprout.interview.service.ExperienceService;
import com.jobsprout.interview.vo.InterviewExperienceVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 面经接口，分页检索支持关键词，发布需学生身份。 */
@RestController
@RequestMapping("/api/interview-experiences")
@RequiredArgsConstructor
public class ExperienceController {
    private final ExperienceService experienceService;

    @GetMapping
    public Result<Page<InterviewExperienceVO>> list(@RequestParam(defaultValue = "1") long page,
                                                    @RequestParam(defaultValue = "10") long size,
                                                    @RequestParam(required = false) String search) {
        return Result.success(experienceService.getExperiences(search, page, size));
    }

    @PostMapping
    public Result<Void> create(@RequestHeader(value = "X-User-Id", required = false) String userId,
                              @RequestHeader(value = "X-Role", required = false) String role,
                              @Valid @RequestBody ExperienceDTO request) {
        requireRole(role, "STUDENT");
        experienceService.createExperience(requireUserId(userId), request);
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
