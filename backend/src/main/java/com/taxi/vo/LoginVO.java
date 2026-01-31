package com.taxi.vo;

import lombok.Data;

/**
 * 登录响应VO
 */
@Data
public class LoginVO {
    private Long userId;
    private String username;
    private String realName;
    private String phone;
    private String avatar;
    private String role;
    private String token;
    
    /** 司机信息(如果是司机角色) */
    private DriverVO driver;
}
