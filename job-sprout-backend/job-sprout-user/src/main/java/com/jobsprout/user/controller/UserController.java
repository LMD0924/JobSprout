package com.jobsprout.user.controller;

import com.jobsprout.common.exception.BusinessException;
import com.jobsprout.common.result.Result;
import com.jobsprout.common.result.ResultCode;
import com.jobsprout.user.dto.ChangePasswordDTO;
import com.jobsprout.user.dto.UpdateProfileDTO;
import com.jobsprout.user.service.UserService;
import com.jobsprout.user.vo.UserProfileVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户资料管理接口，身份由 Gateway 注入的 X-User-Id 请求头提供。
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /** 获取当前用户资料。 */
    @GetMapping("/profile")
    public Result<UserProfileVO> profile(
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        return Result.success(userService.getProfile(requireUserId(userId)));
    }

    /** 更新个人资料。 */
    @PutMapping("/profile")
    public Result<UserProfileVO> updateProfile(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody UpdateProfileDTO request) {
        return Result.success(userService.updateProfile(requireUserId(userId), request));
    }

    /** 修改密码。 */
    @PutMapping("/password")
    public Result<Void> changePassword(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody ChangePasswordDTO request) {
        userService.changePassword(requireUserId(userId), request);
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
