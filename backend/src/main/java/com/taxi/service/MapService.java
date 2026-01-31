package com.taxi.service;

import com.taxi.dto.LocationDTO;
import com.taxi.entity.DriverTrack;
import com.taxi.vo.DriverLocationVO;
import com.taxi.vo.GeofenceVO;
import com.taxi.vo.HeatmapPointVO;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 地图服务接口
 */
public interface MapService {

    /**
     * 上报司机位置
     */
    void reportLocation(LocationDTO dto);

    /**
     * 获取所有在线司机位置
     */
    List<DriverLocationVO> getOnlineDriverLocations();

    /**
     * 获取附近司机
     */
    List<DriverLocationVO> getNearbyDrivers(Double lng, Double lat, Double radiusKm);

    /**
     * 获取司机当前位置
     */
    DriverLocationVO getDriverLocation(Long driverId);

    /**
     * 获取订单轨迹
     */
    List<DriverTrack> getOrderTrack(Long orderId);

    /**
     * 获取司机某时间段轨迹
     */
    List<DriverTrack> getDriverTrack(Long driverId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取订单热力图数据
     */
    List<HeatmapPointVO> getOrderHeatmap(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取所有电子围栏
     */
    List<GeofenceVO> getAllGeofences();

    /**
     * 获取启用的电子围栏
     */
    List<GeofenceVO> getActiveGeofences();

    /**
     * 检查点是否在围栏内
     */
    List<GeofenceVO> checkInGeofence(Double lng, Double lat);
}
