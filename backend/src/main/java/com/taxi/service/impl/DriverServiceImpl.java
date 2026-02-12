package com.taxi.service.impl;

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
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 司机服务实现 - SSM架构
 */
@Service
public class DriverServiceImpl implements DriverService {

    @Autowired
    private DriverMapper driverMapper;
    @Autowired
    private VehicleMapper vehicleMapper;

    @Override
    public PageResult<DriverVO> page(DriverQueryDTO dto) {
        int offset = (dto.getPageNum() - 1) * dto.getPageSize();
        
        List<Driver> drivers = driverMapper.selectPage(offset, dto.getPageSize(),
                dto.getName(), dto.getPhone(), dto.getAuditStatus(), dto.getWorkStatus());
        
        long total = driverMapper.countPage(dto.getName(), dto.getPhone(),
                dto.getAuditStatus(), dto.getWorkStatus());
        
        List<DriverVO> records = drivers.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(records, total, dto.getPageSize(), dto.getPageNum());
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
        Driver driver = driverMapper.selectByUserId(userId);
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
        List<String> workStatusList = Arrays.asList("ONLINE");
        List<Driver> drivers = driverMapper.selectByAuditStatusAndWorkStatusIn("APPROVED", workStatusList);
        
        return drivers.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public long countPending() {
        return driverMapper.countPending();
    }

    private DriverVO convertToVO(Driver driver) {
        DriverVO vo = new DriverVO();
        BeanUtils.copyProperties(driver, vo);
        
        // 获取绑定的车辆
        Vehicle vehicle = vehicleMapper.selectByDriverId(driver.getId());
        if (vehicle != null) {
            VehicleVO vehicleVO = new VehicleVO();
            BeanUtils.copyProperties(vehicle, vehicleVO);
            vo.setVehicle(vehicleVO);
        }
        
        return vo;
    }
}
