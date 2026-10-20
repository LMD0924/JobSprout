package com.jobsprout.resume.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.resume.service.ApplyService;
import com.jobsprout.resume.vo.ApplyRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 学生投递记录接口，路径与前端 /api/applications 对齐。
 */
@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplyService applyService;

    /** 我的投递列表（分页）。 */
    @GetMapping
    public Result<Page<ApplyRecordVO>> myApplications(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(applyService.getMyApplies(requireUserId(userId), pageNum, pageSize));
    }

    /** 投递详情。 */
    @GetMapping("/{id}")
    public Result<ApplyRecordVO> detail(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @PathVariable Long id) {
        return Result.success(applyService.getApplyDetail(requireUserId(userId), id));
    }

    /** 撤回投递。 */
    @DeleteMapping("/{id}")
    public Result<Void> withdraw(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestHeader(value = "X-Role", required = false) String role,
            @PathVariable Long id) {
        requireRole(role, "STUDENT");
        applyService.withdraw(requireUserId(userId), id);
        return Result.success();
    }

    /** 投递统计（各状态数量）。 */
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(applyService.getApplyStats(requireUserId(userId)));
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
        if (!expected.equalsIgnoreCase(actual))
            throw new BusinessException(ResultCode.FORBIDDEN, "当前身份无权执行此操作");
    }
}
