package com.jobsprout.job.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.job.dto.ApplyStatusDTO;
import com.jobsprout.job.dto.CompanyDTO;
import com.jobsprout.job.dto.JobDTO;
import com.jobsprout.job.dto.JobStatusDTO;
import com.jobsprout.job.service.CompanyService;
import com.jobsprout.job.vo.CompanyApplyVO;
import com.jobsprout.job.vo.CompanyDashboardVO;
import com.jobsprout.job.vo.CompanyVO;
import com.jobsprout.job.vo.InterviewVO;
import com.jobsprout.job.vo.JobVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 企业管理接口，覆盖企业信息、职位管理、简历处理及工作台数据。
 * 管理接口仅限企业身份；独立企业详情允许所有登录用户查看。
 */
@RestController
@RequestMapping("/api/company")
@RequiredArgsConstructor
public class CompanyController {
    private final CompanyService companyService;

    /** 获取企业信息。 */
    @GetMapping("/info")
    public Result<CompanyVO> getInfo(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                     @RequestHeader(value = "X-Role", required = false) String role) {
        requireRole(role, "COMPANY");
        return Result.success(companyService.getCompanyInfo(requireUserId(userId)));
    }

    /** 独立企业详情：所有登录身份都可查看完整企业资料。 */
    @GetMapping("/{id}")
    public Result<CompanyVO> detail(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                    @PathVariable Long id) {
        requireUserId(userId);
        return Result.success(companyService.getCompanyDetail(id));
    }

    @GetMapping("/jobs/{id}")
    public Result<JobVO> ownJob(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                @RequestHeader(value = "X-Role", required = false) String role,
                                @PathVariable Long id) {
        requireRole(role, "COMPANY");
        return Result.success(companyService.getOwnJobDetail(requireUserId(userId), id));
    }

    /** 更新企业信息。 */
    @PutMapping("/info")
    public Result<CompanyVO> updateInfo(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                        @RequestHeader(value = "X-Role", required = false) String role,
                                        @Valid @RequestBody CompanyDTO request) {
        requireRole(role, "COMPANY");
        return Result.success(companyService.updateCompanyInfo(requireUserId(userId), request));
    }

    /** 分页查询企业职位。 */
    @GetMapping("/jobs")
    public Result<Page<JobVO>> jobs(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                     @RequestHeader(value = "X-Role", required = false) String role,
                                     @RequestParam(defaultValue = "1") long page,
                                     @RequestParam(defaultValue = "10") long pageSize,
                                     @RequestParam(required = false) Integer status) {
        requireRole(role, "COMPANY");
        return Result.success(companyService.getCompanyJobs(requireUserId(userId), page, pageSize, status));
    }

    /** 发布职位。 */
    @PostMapping("/jobs")
    public Result<JobVO> createJob(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                   @RequestHeader(value = "X-Role", required = false) String role,
                                   @Valid @RequestBody JobDTO request) {
        requireRole(role, "COMPANY");
        return Result.success(companyService.createJob(requireUserId(userId), request));
    }

    /** 更新职位。 */
    @PutMapping("/jobs/{id}")
    public Result<JobVO> updateJob(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                   @RequestHeader(value = "X-Role", required = false) String role,
                                   @PathVariable Long id,
                                   @Valid @RequestBody JobDTO request) {
        requireRole(role, "COMPANY");
        return Result.success(companyService.updateJob(requireUserId(userId), id, request));
    }

    /** 删除职位。 */
    @DeleteMapping("/jobs/{id}")
    public Result<Void> deleteJob(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                  @RequestHeader(value = "X-Role", required = false) String role,
                                  @PathVariable Long id) {
        requireRole(role, "COMPANY");
        companyService.deleteJob(requireUserId(userId), id);
        return Result.success();
    }

    /** 切换职位上下架状态。 */
    @PatchMapping("/jobs/{id}/status")
    public Result<Void> toggleStatus(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                     @RequestHeader(value = "X-Role", required = false) String role,
                                     @PathVariable Long id,
                                     @Valid @RequestBody JobStatusDTO request) {
        requireRole(role, "COMPANY");
        companyService.toggleJobStatus(requireUserId(userId), id, request.getStatus());
        return Result.success();
    }

    /** 分页查询收到的投递简历。 */
    @GetMapping("/resumes")
    public Result<Page<CompanyApplyVO>> resumes(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                                @RequestHeader(value = "X-Role", required = false) String role,
                                                @RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long pageSize,
                                                @RequestParam(required = false) Long jobId,
                                                @RequestParam(required = false) Integer status) {
        requireRole(role, "COMPANY");
        return Result.success(companyService.getCompanyResumes(requireUserId(userId), page, pageSize, jobId, status));
    }

    /** 查看投递简历详情。 */
    @GetMapping("/resumes/{id}")
    public Result<CompanyApplyVO> resumeDetail(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                                @RequestHeader(value = "X-Role", required = false) String role,
                                                @PathVariable Long id) {
        requireRole(role, "COMPANY");
        return Result.success(companyService.getResumeDetail(requireUserId(userId), id));
    }

    /** 更新投递处理状态。 */
    @PatchMapping("/resumes/{id}/status")
    public Result<Void> updateResumeStatus(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                           @RequestHeader(value = "X-Role", required = false) String role,
                                           @PathVariable Long id,
                                           @Valid @RequestBody ApplyStatusDTO request) {
        requireRole(role, "COMPANY");
        companyService.updateResumeStatus(requireUserId(userId), id, request);
        return Result.success();
    }

    /** 工作台统计数据。 */
    @GetMapping("/dashboard")
    public Result<CompanyDashboardVO> dashboard(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                                 @RequestHeader(value = "X-Role", required = false) String role) {
        requireRole(role, "COMPANY");
        return Result.success(companyService.getDashboard(requireUserId(userId)));
    }

    /** 最近投递记录。 */
    @GetMapping("/dashboard/recent")
    public Result<List<CompanyApplyVO>> recent(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                               @RequestHeader(value = "X-Role", required = false) String role) {
        requireRole(role, "COMPANY");
        return Result.success(companyService.getRecentApplications(requireUserId(userId)));
    }

    /** 即将到来的面试安排。 */
    @GetMapping("/dashboard/schedule")
    public Result<List<InterviewVO>> schedule(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                              @RequestHeader(value = "X-Role", required = false) String role,
                                              @RequestParam(required = false) String range) {
        requireRole(role, "COMPANY");
        return Result.success(companyService.getInterviewSchedule(requireUserId(userId), range));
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
        if (!expected.equalsIgnoreCase(actual)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "当前身份无权执行此操作");
        }
    }
}
