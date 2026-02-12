package com.taxi.entity;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统用户实体
 */
@Data
public class SysUser implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 用户名 */
    private String username;

    /** 密码 */
    private String password;

    /** 真实姓名 */
    private String realName;

    /** 手机号 */
    private String phone;

    /** 头像 */
    private String avatar;

    /** 角色: SUPER_ADMIN-超级管理员, COMPANY_ADMIN-公司管理员, DRIVER-司机, PASSENGER-乘客 */
    private String role;

    /** 状态: 0-禁用, 1-正常 */
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    private Integer deleted;
}
