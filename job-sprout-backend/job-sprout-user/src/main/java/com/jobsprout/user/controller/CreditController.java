package com.jobsprout.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.user.dto.CreditAppealDTO;
import com.jobsprout.user.dto.HandleAppealDTO;
import com.jobsprout.user.service.CreditService;
import com.jobsprout.user.vo.CreditOverviewVO;
import com.jobsprout.user.vo.CreditRankingResultVO;
import com.jobsprout.user.vo.CreditRecordVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** 信誉度接口，身份由 Gateway 注入的 X-User-Id 请求头提供。 */
@RestController
@RequestMapping("/api/credit")
@RequiredArgsConstructor
public class CreditController {
    private final CreditService creditService;

    /** 当前用户信誉度概览（分数、等级、最近变更记录）。 */
    @GetMapping("/my")
    public Result<CreditOverviewVO> my(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(creditService.getOverview(requireUserId(userId)));
    }

    /** 当前用户的信誉度变更记录（分页）。 */
    @GetMapping("/records")
    public Result<Page<CreditRecordVO>> records(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize) {
        return Result.success(creditService.getRecords(requireUserId(userId), pageNum, pageSize));
    }

    /** 申诉扣分记录（仅限本人）。 */
    @PostMapping("/appeal")
    public Result<Void> appeal(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody CreditAppealDTO request) {
        creditService.appeal(requireUserId(userId), request);
        return Result.success();
    }

    /** 信誉度排行榜：个人榜（学生）与企业榜各前 10。 */
    @GetMapping("/ranking")
    public Result<CreditRankingResultVO> ranking() {
        return Result.success(creditService.getRanking());
    }

    /**
     * 管理员处理申诉：approve=true 时撤销扣分并恢复信誉度，同时更新申诉状态为通过/驳回。
     *
     * 说明：按模块划分，此管理员接口更适合放在 job-sprout-admin 模块；
     * 因申诉记录与信誉度业务均在本模块，暂放于此，管理员身份由网关统一校验，后续可迁移至 admin 模块。
     */
    @PostMapping("/admin/appeal/{id}/handle")
    public Result<Void> handleAppeal(@PathVariable Long id,
                                     @RequestBody HandleAppealDTO request) {
        creditService.handleAppeal(id, request);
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
}
