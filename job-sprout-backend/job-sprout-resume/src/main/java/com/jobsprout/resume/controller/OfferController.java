package com.jobsprout.resume.controller;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.resume.dto.OfferDTO;
import com.jobsprout.resume.dto.OfferRespondDTO;
import com.jobsprout.resume.service.OfferService;
import com.jobsprout.resume.vo.OfferVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Offer 发放与应答接口，用户身份由网关注入的 X-User-Id 请求头提供。
 *
 * <p>网关需新增以下路由（当前 resume 模块只配置了 /api/resume/**、/api/apply/**、/api/applications/**）：
 * <pre>
 * - id: offer-service
 *   uri: lb://job-sprout-resume
 *   predicates: [Path=/api/offers, Path=/api/offers/**]
 * </pre>
 */
@RestController
@RequestMapping("/api/offers")
@RequiredArgsConstructor
public class OfferController {
    private final OfferService offerService;

    /** 企业 HR 发放 Offer。 */
    @PostMapping
    public Result<OfferVO> issue(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                 @Valid @RequestBody OfferDTO request) {
        return Result.success(offerService.issue(requireUserId(userId), request));
    }

    /** 当前学生收到的 Offer 列表。 */
    @GetMapping("/mine")
    public Result<List<OfferVO>> mine(@RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(offerService.getMine(requireUserId(userId)));
    }

    /** 当前企业发放的 Offer 列表。 */
    @GetMapping("/company")
    public Result<List<OfferVO>> company(@RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(offerService.getCompany(requireUserId(userId)));
    }

    /** 学生接受或拒绝 Offer。 */
    @PostMapping("/{id}/respond")
    public Result<OfferVO> respond(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                   @PathVariable Long id, @Valid @RequestBody OfferRespondDTO request) {
        return Result.success(offerService.respond(requireUserId(userId), id, request));
    }

    /** Offer 详情。 */
    @GetMapping("/{id}")
    public Result<OfferVO> detail(@RequestHeader(value = "X-User-Id", required = false) String userId,
                                  @PathVariable Long id) {
        return Result.success(offerService.getDetail(requireUserId(userId), id));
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
