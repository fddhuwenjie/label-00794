package com.taxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taxi.common.PageResult;
import com.taxi.dto.DriverAuditDTO;
import com.taxi.dto.DriverQueryDTO;
import com.taxi.entity.Driver;
import com.taxi.entity.Vehicle;
import com.taxi.exception.BusinessException;
import com.taxi.mapper.DriverMapper;
import com.taxi.mapper.VehicleMapper;
import com.taxi.service.DriverService;
import com.taxi.vo.DriverVO;
import com.taxi.vo.VehicleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 司机服务实现
 */
@Service
@RequiredArgsConstructor
public class DriverServiceImpl implements DriverService {

    private final DriverMapper driverMapper;
    private final VehicleMapper vehicleMapper;

    @Override
    public PageResult<DriverVO> page(DriverQueryDTO dto) {
        Page<Driver> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        
        LambdaQueryWrapper<Driver> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Driver::getDeleted, 0);
        
        if (StringUtils.hasText(dto.getName())) {
            wrapper.like(Driver::getName, dto.getName());
        }
        if (StringUtils.hasText(dto.getPhone())) {
            wrapper.like(Driver::getPhone, dto.getPhone());
        }
        if (StringUtils.hasText(dto.getAuditStatus())) {
            wrapper.eq(Driver::getAuditStatus, dto.getAuditStatus());
        }
        if (StringUtils.hasText(dto.getWorkStatus())) {
            wrapper.eq(Driver::getWorkStatus, dto.getWorkStatus());
        }
        
        wrapper.orderByDesc(Driver::getCreateTime);
        
        Page<Driver> result = driverMapper.selectPage(page, wrapper);
        
        List<DriverVO> records = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(records, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public DriverVO getById(Long id) {
        Driver driver = driverMapper.selectById(id);
        if (driver == null || driver.getDeleted() == 1) {
            throw new BusinessException("司机不存在");
        }
        return convertToVO(driver);
    }

    @Override
    public DriverVO getByUserId(Long userId) {
        Driver driver = driverMapper.selectOne(
                new LambdaQueryWrapper<Driver>()
                        .eq(Driver::getUserId, userId)
                        .eq(Driver::getDeleted, 0)
        );
        if (driver == null) {
            return null;
        }
        return convertToVO(driver);
    }

    @Override
    @Transactional
    public void audit(DriverAuditDTO dto) {
        Driver driver = driverMapper.selectById(dto.getDriverId());
        if (driver == null || driver.getDeleted() == 1) {
            throw new BusinessException("司机不存在");
        }
        
        if (!"PENDING".equals(driver.getAuditStatus())) {
            throw new BusinessException("该司机已审核");
        }
        
        driver.setAuditStatus(dto.getAuditStatus());
        driver.setAuditRemark(dto.getAuditRemark());
        driver.setAuditTime(LocalDateTime.now());
        
        driverMapper.updateById(driver);
    }

    @Override
    @Transactional
    public void updateWorkStatus(Long driverId, String workStatus) {
        Driver driver = driverMapper.selectById(driverId);
        if (driver == null || driver.getDeleted() == 1) {
            throw new BusinessException("司机不存在");
        }
        
        if (!"APPROVED".equals(driver.getAuditStatus())) {
            throw new BusinessException("司机未通过审核，无法更改工作状态");
        }
        
        driver.setWorkStatus(workStatus);
        driverMapper.updateById(driver);
    }

    @Override
    public List<DriverVO> getOnlineDrivers() {
        List<Driver> drivers = driverMapper.selectList(
                new LambdaQueryWrapper<Driver>()
                        .eq(Driver::getWorkStatus, "ONLINE")
                        .eq(Driver::getAuditStatus, "APPROVED")
                        .eq(Driver::getDeleted, 0)
        );
        
        return drivers.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public long countPending() {
        return driverMapper.selectCount(
                new LambdaQueryWrapper<Driver>()
                        .eq(Driver::getAuditStatus, "PENDING")
                        .eq(Driver::getDeleted, 0)
        );
    }

    private DriverVO convertToVO(Driver driver) {
        DriverVO vo = new DriverVO();
        BeanUtils.copyProperties(driver, vo);
        
        // 获取绑定的车辆
        Vehicle vehicle = vehicleMapper.selectOne(
                new LambdaQueryWrapper<Vehicle>()
                        .eq(Vehicle::getDriverId, driver.getId())
                        .eq(Vehicle::getDeleted, 0)
        );
        if (vehicle != null) {
            VehicleVO vehicleVO = new VehicleVO();
            BeanUtils.copyProperties(vehicle, vehicleVO);
            vo.setVehicle(vehicleVO);
        }
        
        return vo;
    }
}
