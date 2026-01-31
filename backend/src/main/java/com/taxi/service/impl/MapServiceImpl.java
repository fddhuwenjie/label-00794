package com.taxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taxi.dto.LocationDTO;
import com.taxi.entity.*;
import com.taxi.mapper.*;
import com.taxi.service.MapService;
import com.taxi.vo.DriverLocationVO;
import com.taxi.vo.GeofenceVO;
import com.taxi.vo.HeatmapPointVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 地图服务实现
 */
@Service
@RequiredArgsConstructor
public class MapServiceImpl implements MapService {

    private final DriverLocationMapper driverLocationMapper;
    private final DriverTrackMapper driverTrackMapper;
    private final DriverMapper driverMapper;
    private final VehicleMapper vehicleMapper;
    private final OrderMapper orderMapper;
    private final GeofenceMapper geofenceMapper;

    private static final Map<String, String> GEOFENCE_TYPE_MAP = new HashMap<>();
    static {
        GEOFENCE_TYPE_MAP.put("AIRPORT", "机场");
        GEOFENCE_TYPE_MAP.put("STATION", "火车站");
        GEOFENCE_TYPE_MAP.put("HOSPITAL", "医院");
        GEOFENCE_TYPE_MAP.put("SCENIC", "景区");
        GEOFENCE_TYPE_MAP.put("OTHER", "其他");
    }

    @Override
    @Transactional
    public void reportLocation(LocationDTO dto) {
        // 更新或插入司机位置
        DriverLocation location = driverLocationMapper.selectOne(
                new LambdaQueryWrapper<DriverLocation>()
                        .eq(DriverLocation::getDriverId, dto.getDriverId())
        );

        if (location == null) {
            location = new DriverLocation();
            location.setDriverId(dto.getDriverId());
            location.setLng(dto.getLng());
            location.setLat(dto.getLat());
            location.setSpeed(dto.getSpeed());
            location.setDirection(dto.getDirection());
            location.setUpdateTime(LocalDateTime.now());
            driverLocationMapper.insert(location);
        } else {
            location.setLng(dto.getLng());
            location.setLat(dto.getLat());
            location.setSpeed(dto.getSpeed());
            location.setDirection(dto.getDirection());
            location.setUpdateTime(LocalDateTime.now());
            driverLocationMapper.updateById(location);
        }

        // 如果有订单ID，记录轨迹
        if (dto.getOrderId() != null) {
            DriverTrack track = new DriverTrack();
            track.setDriverId(dto.getDriverId());
            track.setOrderId(dto.getOrderId());
            track.setLng(dto.getLng());
            track.setLat(dto.getLat());
            track.setSpeed(dto.getSpeed());
            track.setRecordTime(LocalDateTime.now());
            driverTrackMapper.insert(track);
        }
    }

    @Override
    public List<DriverLocationVO> getOnlineDriverLocations() {
        List<Driver> onlineDrivers = driverMapper.selectList(
                new LambdaQueryWrapper<Driver>()
                        .in(Driver::getWorkStatus, Arrays.asList("ONLINE", "BUSY"))
                        .eq(Driver::getAuditStatus, "APPROVED")
                        .eq(Driver::getDeleted, 0)
        );

        return onlineDrivers.stream()
                .map(this::buildDriverLocationVO)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<DriverLocationVO> getNearbyDrivers(Double lng, Double lat, Double radiusKm) {
        List<DriverLocation> locations = driverLocationMapper.findNearbyDrivers(lng, lat, radiusKm);
        
        return locations.stream()
                .map(loc -> {
                    Driver driver = driverMapper.selectById(loc.getDriverId());
                    if (driver == null) return null;
                    return buildDriverLocationVO(driver, loc);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public DriverLocationVO getDriverLocation(Long driverId) {
        Driver driver = driverMapper.selectById(driverId);
        if (driver == null) {
            return null;
        }
        return buildDriverLocationVO(driver);
    }

    @Override
    public List<DriverTrack> getOrderTrack(Long orderId) {
        return driverTrackMapper.selectList(
                new LambdaQueryWrapper<DriverTrack>()
                        .eq(DriverTrack::getOrderId, orderId)
                        .orderByAsc(DriverTrack::getRecordTime)
        );
    }

    @Override
    public List<DriverTrack> getDriverTrack(Long driverId, LocalDateTime startTime, LocalDateTime endTime) {
        return driverTrackMapper.selectList(
                new LambdaQueryWrapper<DriverTrack>()
                        .eq(DriverTrack::getDriverId, driverId)
                        .ge(DriverTrack::getRecordTime, startTime)
                        .le(DriverTrack::getRecordTime, endTime)
                        .orderByAsc(DriverTrack::getRecordTime)
        );
    }

    @Override
    public List<HeatmapPointVO> getOrderHeatmap(LocalDateTime startTime, LocalDateTime endTime) {
        // 获取时间段内的订单起点，生成热力图数据
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .ge(Order::getOrderTime, startTime)
                        .le(Order::getOrderTime, endTime)
                        .eq(Order::getDeleted, 0)
                        .isNotNull(Order::getStartLng)
                        .isNotNull(Order::getStartLat)
        );

        // 按区域聚合
        Map<String, HeatmapPointVO> heatmap = new HashMap<>();
        for (Order order : orders) {
            // 简化处理：按0.01度(约1km)网格聚合
            double lng = Math.round(order.getStartLng().doubleValue() * 100) / 100.0;
            double lat = Math.round(order.getStartLat().doubleValue() * 100) / 100.0;
            String key = lng + "," + lat;
            
            HeatmapPointVO point = heatmap.getOrDefault(key, new HeatmapPointVO(lng, lat, 0));
            point.setCount(point.getCount() + 1);
            heatmap.put(key, point);
        }

        return new ArrayList<>(heatmap.values());
    }

    @Override
    public List<GeofenceVO> getAllGeofences() {
        List<Geofence> geofences = geofenceMapper.selectList(null);
        return geofences.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<GeofenceVO> getActiveGeofences() {
        List<Geofence> geofences = geofenceMapper.selectList(
                new LambdaQueryWrapper<Geofence>()
                        .eq(Geofence::getStatus, 1)
        );
        return geofences.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<GeofenceVO> checkInGeofence(Double lng, Double lat) {
        List<Geofence> geofences = geofenceMapper.selectList(
                new LambdaQueryWrapper<Geofence>()
                        .eq(Geofence::getStatus, 1)
        );

        return geofences.stream()
                .filter(fence -> isInGeofence(lng, lat, fence))
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private boolean isInGeofence(Double lng, Double lat, Geofence fence) {
        // 简化实现：判断是否在圆形围栏内
        if (fence.getCenterLng() == null || fence.getCenterLat() == null || fence.getRadius() == null) {
            return false;
        }
        
        double distance = calculateDistance(lng, lat, fence.getCenterLng(), fence.getCenterLat());
        return distance <= fence.getRadius();
    }

    private double calculateDistance(double lng1, double lat1, double lng2, double lat2) {
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double a = radLat1 - radLat2;
        double b = Math.toRadians(lng1) - Math.toRadians(lng2);
        double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2) +
                Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)));
        return s * 6371000; // 返回米
    }

    private DriverLocationVO buildDriverLocationVO(Driver driver) {
        DriverLocation location = driverLocationMapper.selectOne(
                new LambdaQueryWrapper<DriverLocation>()
                        .eq(DriverLocation::getDriverId, driver.getId())
        );
        return buildDriverLocationVO(driver, location);
    }

    private DriverLocationVO buildDriverLocationVO(Driver driver, DriverLocation location) {
        if (location == null) {
            return null;
        }

        DriverLocationVO vo = new DriverLocationVO();
        vo.setId(location.getId());
        vo.setDriverId(driver.getId());
        vo.setDriverName(driver.getName());
        vo.setDriverPhone(driver.getPhone());
        vo.setWorkStatus(driver.getWorkStatus());
        vo.setLng(location.getLng());
        vo.setLat(location.getLat());
        vo.setSpeed(location.getSpeed());
        vo.setDirection(location.getDirection());
        vo.setUpdateTime(location.getUpdateTime());

        // 获取车牌号
        Vehicle vehicle = vehicleMapper.selectOne(
                new LambdaQueryWrapper<Vehicle>()
                        .eq(Vehicle::getDriverId, driver.getId())
                        .eq(Vehicle::getDeleted, 0)
        );
        if (vehicle != null) {
            vo.setPlateNo(vehicle.getPlateNo());
        }

        return vo;
    }

    private GeofenceVO convertToVO(Geofence geofence) {
        GeofenceVO vo = new GeofenceVO();
        BeanUtils.copyProperties(geofence, vo);
        vo.setTypeText(GEOFENCE_TYPE_MAP.get(geofence.getType()));
        return vo;
    }
}
