package com.taxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taxi.dto.DriverRegisterDTO;
import com.taxi.dto.LoginDTO;
import com.taxi.dto.RegisterDTO;
import com.taxi.entity.Driver;
import com.taxi.entity.SysUser;
import com.taxi.entity.Vehicle;
import com.taxi.exception.BusinessException;
import com.taxi.mapper.DriverMapper;
import com.taxi.mapper.SysUserMapper;
import com.taxi.mapper.VehicleMapper;
import com.taxi.security.UserDetailsImpl;
import com.taxi.service.AuthService;
import com.taxi.util.JwtUtil;
import com.taxi.vo.DriverVO;
import com.taxi.vo.LoginVO;
import com.taxi.vo.VehicleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 认证服务实现
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final SysUserMapper sysUserMapper;
    private final DriverMapper driverMapper;
    private final VehicleMapper vehicleMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public LoginVO login(LoginDTO dto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        
        String token = jwtUtil.generateToken(userDetails.getId(), userDetails.getUsername(), userDetails.getRole());
        
        return buildLoginVO(userDetails.getId(), token);
    }

    @Override
    @Transactional
    public void register(RegisterDTO dto) {
        // 检查用户名是否存在
        if (existsByUsername(dto.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        
        // 检查手机号是否存在
        if (existsByPhone(dto.getPhone())) {
            throw new BusinessException("手机号已被注册");
        }
        
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setRealName(dto.getRealName());
        user.setRole(dto.getRole() != null ? dto.getRole() : "PASSENGER");
        user.setStatus(1);
        
        sysUserMapper.insert(user);
    }

    @Override
    @Transactional
    public void registerDriver(DriverRegisterDTO dto) {
        // 检查用户名是否存在
        if (existsByUsername(dto.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        
        // 检查手机号是否存在
        if (existsByPhone(dto.getPhone())) {
            throw new BusinessException("手机号已被注册");
        }
        
        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setPhone(dto.getPhone());
        user.setRealName(dto.getName());
        user.setRole("DRIVER");
        user.setStatus(1);
        sysUserMapper.insert(user);
        
        // 创建司机信息
        Driver driver = new Driver();
        driver.setUserId(user.getId());
        driver.setName(dto.getName());
        driver.setPhone(dto.getPhone());
        driver.setIdCard(dto.getIdCard());
        driver.setIdCardFront(dto.getIdCardFront());
        driver.setIdCardBack(dto.getIdCardBack());
        driver.setLicenseNo(dto.getLicenseNo());
        driver.setLicenseImage(dto.getLicenseImage());
        driver.setQualificationNo(dto.getQualificationNo());
        driver.setQualificationImage(dto.getQualificationImage());
        driver.setAuditStatus("PENDING");
        driver.setWorkStatus("OFFLINE");
        
        driverMapper.insert(driver);
    }

    @Override
    public LoginVO getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException(401, "未登录");
        }
        
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return buildLoginVO(userDetails.getId(), null);
    }

    private LoginVO buildLoginVO(Long userId, String token) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setRealName(user.getRealName());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setRole(user.getRole());
        vo.setToken(token);
        
        // 如果是司机，获取司机信息
        if ("DRIVER".equals(user.getRole())) {
            Driver driver = driverMapper.selectOne(
                    new LambdaQueryWrapper<Driver>()
                            .eq(Driver::getUserId, userId)
                            .eq(Driver::getDeleted, 0)
            );
            if (driver != null) {
                DriverVO driverVO = new DriverVO();
                BeanUtils.copyProperties(driver, driverVO);
                
                // 获取绑定的车辆信息
                Vehicle vehicle = vehicleMapper.selectOne(
                        new LambdaQueryWrapper<Vehicle>()
                                .eq(Vehicle::getDriverId, driver.getId())
                                .eq(Vehicle::getDeleted, 0)
                );
                if (vehicle != null) {
                    VehicleVO vehicleVO = new VehicleVO();
                    BeanUtils.copyProperties(vehicle, vehicleVO);
                    driverVO.setVehicle(vehicleVO);
                }
                
                vo.setDriver(driverVO);
            }
        }
        
        return vo;
    }

    private boolean existsByUsername(String username) {
        return sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username)
                        .eq(SysUser::getDeleted, 0)
        ) > 0;
    }

    private boolean existsByPhone(String phone) {
        return sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getPhone, phone)
                        .eq(SysUser::getDeleted, 0)
        ) > 0;
    }
}
