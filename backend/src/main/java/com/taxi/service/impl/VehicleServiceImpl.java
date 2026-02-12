package com.taxi.service.impl;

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
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 车辆服务实现 - SSM架构
 */
@Service
public class VehicleServiceImpl implements VehicleService {

    @Autowired
    private VehicleMapper vehicleMapper;
    @Autowired
    private DriverMapper driverMapper;

    @Override
    public PageResult<VehicleVO> page(VehicleQueryDTO dto) {
        int offset = (dto.getPageNum() - 1) * dto.getPageSize();
        
        List<Vehicle> vehicles = vehicleMapper.selectPage(offset, dto.getPageSize(),
                dto.getPlateNo(), dto.getBrand(), dto.getStatus(), dto.getDriverId());
        
        long total = vehicleMapper.countPage(dto.getPlateNo(), dto.getBrand(),
                dto.getStatus(), dto.getDriverId());
        
        List<VehicleVO> records = vehicles.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(records, total, dto.getPageSize(), dto.getPageNum());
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
        vehicle.setDeleted(0);
        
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
        
        vehicleMapper.deleteById(id);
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
        Vehicle existVehicle = vehicleMapper.selectByDriverId(driverId);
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
        List<Vehicle> vehicles = vehicleMapper.selectPage(0, 1000, null, null, "AVAILABLE", null);
        
        return vehicles.stream()
                .filter(v -> v.getDriverId() == null)
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public VehicleVO getByDriverId(Long driverId) {
        Vehicle vehicle = vehicleMapper.selectByDriverId(driverId);
        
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
        Vehicle vehicle = vehicleMapper.selectByPlateNo(plateNo);
        if (vehicle == null) {
            return false;
        }
        if (excludeId != null && vehicle.getId().equals(excludeId)) {
            return false;
        }
        return true;
    }
}
