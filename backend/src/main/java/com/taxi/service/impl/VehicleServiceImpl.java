package com.taxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taxi.common.PageResult;
import com.taxi.dto.VehicleDTO;
import com.taxi.dto.VehicleQueryDTO;
import com.taxi.entity.Driver;
import com.taxi.entity.Vehicle;
import com.taxi.exception.BusinessException;
import com.taxi.mapper.DriverMapper;
import com.taxi.mapper.VehicleMapper;
import com.taxi.service.VehicleService;
import com.taxi.vo.VehicleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 车辆服务实现
 */
@Service
@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService {

    private final VehicleMapper vehicleMapper;
    private final DriverMapper driverMapper;

    @Override
    public PageResult<VehicleVO> page(VehicleQueryDTO dto) {
        Page<Vehicle> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Vehicle::getDeleted, 0);
        
        if (StringUtils.hasText(dto.getPlateNo())) {
            wrapper.like(Vehicle::getPlateNo, dto.getPlateNo());
        }
        if (StringUtils.hasText(dto.getBrand())) {
            wrapper.like(Vehicle::getBrand, dto.getBrand());
        }
        if (StringUtils.hasText(dto.getStatus())) {
            wrapper.eq(Vehicle::getStatus, dto.getStatus());
        }
        if (dto.getDriverId() != null) {
            wrapper.eq(Vehicle::getDriverId, dto.getDriverId());
        }
        
        wrapper.orderByDesc(Vehicle::getCreateTime);
        
        Page<Vehicle> result = vehicleMapper.selectPage(page, wrapper);
        
        List<VehicleVO> records = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(records, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public VehicleVO getById(Long id) {
        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null || vehicle.getDeleted() == 1) {
            throw new BusinessException("车辆不存在");
        }
        return convertToVO(vehicle);
    }

    @Override
    @Transactional
    public void add(VehicleDTO dto) {
        // 检查车牌号是否存在
        if (existsByPlateNo(dto.getPlateNo(), null)) {
            throw new BusinessException("车牌号已存在");
        }
        
        Vehicle vehicle = new Vehicle();
        BeanUtils.copyProperties(dto, vehicle);
        vehicle.setStatus("AVAILABLE");
        
        vehicleMapper.insert(vehicle);
    }

    @Override
    @Transactional
    public void update(VehicleDTO dto) {
        Vehicle vehicle = vehicleMapper.selectById(dto.getId());
        if (vehicle == null || vehicle.getDeleted() == 1) {
            throw new BusinessException("车辆不存在");
        }
        
        // 检查车牌号是否存在
        if (existsByPlateNo(dto.getPlateNo(), dto.getId())) {
            throw new BusinessException("车牌号已存在");
        }
        
        BeanUtils.copyProperties(dto, vehicle);
        vehicleMapper.updateById(vehicle);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Vehicle vehicle = vehicleMapper.selectById(id);
        if (vehicle == null || vehicle.getDeleted() == 1) {
            throw new BusinessException("车辆不存在");
        }
        
        if (vehicle.getDriverId() != null) {
            throw new BusinessException("请先解绑司机后再删除");
        }
        
        vehicle.setDeleted(1);
        vehicleMapper.updateById(vehicle);
    }

    @Override
    @Transactional
    public void bindDriver(Long vehicleId, Long driverId) {
        Vehicle vehicle = vehicleMapper.selectById(vehicleId);
        if (vehicle == null || vehicle.getDeleted() == 1) {
            throw new BusinessException("车辆不存在");
        }
        
        Driver driver = driverMapper.selectById(driverId);
        if (driver == null || driver.getDeleted() == 1) {
            throw new BusinessException("司机不存在");
        }
        
        if (!"APPROVED".equals(driver.getAuditStatus())) {
            throw new BusinessException("司机未通过审核");
        }
        
        // 检查司机是否已绑定其他车辆
        Vehicle existVehicle = vehicleMapper.selectOne(
                new LambdaQueryWrapper<Vehicle>()
                        .eq(Vehicle::getDriverId, driverId)
                        .eq(Vehicle::getDeleted, 0)
        );
        if (existVehicle != null && !existVehicle.getId().equals(vehicleId)) {
            throw new BusinessException("司机已绑定其他车辆");
        }
        
        vehicle.setDriverId(driverId);
        vehicle.setStatus("IN_USE");
        vehicleMapper.updateById(vehicle);
    }

    @Override
    @Transactional
    public void unbindDriver(Long vehicleId) {
        Vehicle vehicle = vehicleMapper.selectById(vehicleId);
        if (vehicle == null || vehicle.getDeleted() == 1) {
            throw new BusinessException("车辆不存在");
        }
        
        vehicle.setDriverId(null);
        vehicle.setStatus("AVAILABLE");
        vehicleMapper.updateById(vehicle);
    }

    @Override
    public List<VehicleVO> getAvailableVehicles() {
        List<Vehicle> vehicles = vehicleMapper.selectList(
                new LambdaQueryWrapper<Vehicle>()
                        .isNull(Vehicle::getDriverId)
                        .eq(Vehicle::getStatus, "AVAILABLE")
                        .eq(Vehicle::getDeleted, 0)
        );
        
        return vehicles.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public VehicleVO getByDriverId(Long driverId) {
        Vehicle vehicle = vehicleMapper.selectOne(
                new LambdaQueryWrapper<Vehicle>()
                        .eq(Vehicle::getDriverId, driverId)
                        .eq(Vehicle::getDeleted, 0)
        );
        
        if (vehicle == null) {
            return null;
        }
        return convertToVO(vehicle);
    }

    private VehicleVO convertToVO(Vehicle vehicle) {
        VehicleVO vo = new VehicleVO();
        BeanUtils.copyProperties(vehicle, vo);
        
        // 获取司机名称
        if (vehicle.getDriverId() != null) {
            Driver driver = driverMapper.selectById(vehicle.getDriverId());
            if (driver != null) {
                vo.setDriverName(driver.getName());
            }
        }
        
        return vo;
    }

    private boolean existsByPlateNo(String plateNo, Long excludeId) {
        LambdaQueryWrapper<Vehicle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Vehicle::getPlateNo, plateNo);
        wrapper.eq(Vehicle::getDeleted, 0);
        if (excludeId != null) {
            wrapper.ne(Vehicle::getId, excludeId);
        }
        return vehicleMapper.selectCount(wrapper) > 0;
    }
}
