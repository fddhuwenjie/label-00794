package com.taxi.service;

import com.taxi.common.PageResult;
import com.taxi.dto.VehicleDTO;
import com.taxi.dto.VehicleQueryDTO;
import com.taxi.vo.VehicleVO;

import java.util.List;

/**
 * 车辆服务接口
 */
public interface VehicleService {

    /**
     * 分页查询车辆列表
     */
    PageResult<VehicleVO> page(VehicleQueryDTO dto);

    /**
     * 获取车辆详情
     */
    VehicleVO getById(Long id);

    /**
     * 添加车辆
     */
    void add(VehicleDTO dto);

    /**
     * 更新车辆
     */
    void update(VehicleDTO dto);

    /**
     * 删除车辆
     */
    void delete(Long id);

    /**
     * 绑定司机
     */
    void bindDriver(Long vehicleId, Long driverId);

    /**
     * 解绑司机
     */
    void unbindDriver(Long vehicleId);

    /**
     * 获取可用车辆列表(未绑定司机)
     */
    List<VehicleVO> getAvailableVehicles();

    /**
     * 根据司机ID获取车辆
     */
    VehicleVO getByDriverId(Long driverId);
}
