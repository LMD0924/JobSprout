package com.jobsprout.job.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.job.dto.ApplyDTO;
import com.jobsprout.job.dto.JobDTO;
import com.jobsprout.job.service.JobService;
import com.jobsprout.job.vo.JobVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 职位接口，面向学生搜索、收藏、投递及企业发布管理。
 * 身份由 Gateway 注入的 X-User-Id / X-Role 请求头提供。
 */
@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {
    private final JobService jobService;

    /** 分页搜索职位（支持关键词、城市、薪资、经验、标签、排序筛选）。 */
    @GetMapping
    public Result<Page<JobVO>> search(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String salary,
            @RequestParam(required = false) String exp,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String sort) {
        return Result.success(jobService.searchJobs(page, pageSize, search, city, salary, exp, tag, sort, optionalUserId(userId)));
    }

    /** 查看职位详情。 */
    @GetMapping("/{id}")
    public Result<JobVO> detail(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                @PathVariable Long id) {
        Long uid = optionalUserId(userId);
        return Result.success(jobService.getJobDetail(id, uid));
    }

    /** 推荐职位（热门优先）。 */
    @GetMapping("/recommend")
    public Result<List<JobVO>> recommend() {
        return Result.success(jobService.recommendJobs());
    }

    /** 发布职位（仅企业）。 */
    @PostMapping
    public Result<JobVO> create(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                @RequestHeader(value = "X-Role", required = false) String role,
                                @Valid @RequestBody JobDTO request) {
        requireRole(role, "COMPANY");
        return Result.success(jobService.createJob(requireUserId(userId), request));
    }

    /** 更新职位（仅企业）。 */
    @PutMapping("/{id}")
    public Result<JobVO> update(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                @RequestHeader(value = "X-Role", required = false) String role,
                                @PathVariable Long id,
                                @Valid @RequestBody JobDTO request) {
        requireRole(role, "COMPANY");
        return Result.success(jobService.updateJob(requireUserId(userId), id, request));
    }

    /** 删除/下架职位（仅企业）。 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@RequestHeader(value = "X-User-Id", required = false) String userId,
                               @RequestHeader(value = "X-Role", required = false) String role,
                               @PathVariable Long id) {
        requireRole(role, "COMPANY");
        jobService.deleteJob(requireUserId(userId), id);
        return Result.success();
    }

    /** 投递职位（仅学生）。 */
    @PostMapping("/{id}/apply")
    public Result<Void> apply(@RequestHeader(value = "X-User-Id", required = false) String userId,
                             @RequestHeader(value = "X-Role", required = false) String role,
                             @PathVariable Long id,
                             @Valid @RequestBody ApplyDTO request) {
        requireRole(role, "STUDENT");
        jobService.applyJob(requireUserId(userId), id, request.getResumeId());
        return Result.success();
    }

    /** 收藏职位（仅学生）。 */
    @PostMapping("/{id}/favorite")
    public Result<Boolean> favorite(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                    @RequestHeader(value = "X-Role", required = false) String role,
                                    @PathVariable Long id) {
        requireRole(role, "STUDENT");
        return Result.success(jobService.setFavorite(requireUserId(userId), id, true));
    }

    /** 取消收藏（仅学生）。 */
    @DeleteMapping("/{id}/favorite")
    public Result<Void> unfavorite(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                   @RequestHeader(value = "X-Role", required = false) String role,
                                   @PathVariable Long id) {
        requireRole(role, "STUDENT");
        jobService.setFavorite(requireUserId(userId), id, false);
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

    private Long optionalUserId(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void requireRole(String actual, String expected) {
        if (!expected.equalsIgnoreCase(actual)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "当前身份无权执行此操作");
        }
    }
}
