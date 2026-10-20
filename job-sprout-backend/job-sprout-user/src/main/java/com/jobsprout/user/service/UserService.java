package com.jobsprout.user.service;

import com.jobsprout.user.dto.ChangePasswordDTO;
import com.jobsprout.user.dto.UpdateProfileDTO;
import com.jobsprout.user.vo.UserProfileVO;

/**
 * 用户资料管理服务。
 */
public interface UserService {
    UserProfileVO getProfile(Long userId);
    UserProfileVO updateProfile(Long userId, UpdateProfileDTO request);
    void changePassword(Long userId, ChangePasswordDTO request);
}
