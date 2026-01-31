package com.taxi.service;

import com.taxi.dto.DriverRegisterDTO;
import com.taxi.dto.LoginDTO;
import com.taxi.dto.RegisterDTO;
import com.taxi.vo.LoginVO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 登录
     */
    LoginVO login(LoginDTO dto);

    /**
     * 注册(乘客)
     */
    void register(RegisterDTO dto);

    /**
     * 司机注册
     */
    void registerDriver(DriverRegisterDTO dto);

    /**
     * 获取当前登录用户信息
     */
    LoginVO getCurrentUser();
}
