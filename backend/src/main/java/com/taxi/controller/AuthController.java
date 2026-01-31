package com.taxi.controller;

import com.taxi.common.Result;
import com.taxi.dto.DriverRegisterDTO;
import com.taxi.dto.LoginDTO;
import com.taxi.dto.RegisterDTO;
import com.taxi.service.AuthService;
import com.taxi.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@Tag(name = "认证管理")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "登录")
    @PostMapping("/login")
    public Result<LoginVO> login(@Validated @RequestBody LoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    @Operation(summary = "注册(乘客)")
    @PostMapping("/register")
    public Result<Void> register(@Validated @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success("注册成功", null);
    }

    @Operation(summary = "司机注册")
    @PostMapping("/register/driver")
    public Result<Void> registerDriver(@Validated @RequestBody DriverRegisterDTO dto) {
        authService.registerDriver(dto);
        return Result.success("注册成功，请等待审核", null);
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/current")
    public Result<LoginVO> getCurrentUser() {
        return Result.success(authService.getCurrentUser());
    }
}
