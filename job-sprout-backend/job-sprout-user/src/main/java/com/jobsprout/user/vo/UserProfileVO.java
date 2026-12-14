package com.jobsprout.user.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户资料展示对象（不含密码）。
 */
@Data
public class UserProfileVO {
    private Long id;
    private String username;
    private String nickname;
    private String role;
    private String email;
    private String phone;
    private String avatar;
    private Integer status;
    /** 信誉度（满分 100）。 */
    private Integer creditScore;
    private LocalDateTime createTime;
}
