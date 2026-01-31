package com.taxi.controller;

import com.taxi.common.Result;
import com.taxi.dto.LocationDTO;
import com.taxi.entity.DriverTrack;
import com.taxi.service.MapService;
import com.taxi.vo.DriverLocationVO;
import com.taxi.vo.GeofenceVO;
import com.taxi.vo.HeatmapPointVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 地图控制器
 */
@Tag(name = "地图服务")
@RestController
@RequestMapping("/map")
@RequiredArgsConstructor
public class MapController {

    private final MapService mapService;

    @Operation(summary = "上报位置")
    @PostMapping("/location")
    public Result<Void> reportLocation(@Validated @RequestBody LocationDTO dto) {
        mapService.reportLocation(dto);
        return Result.success();
    }

    @Operation(summary = "获取所有在线司机位置")
    @GetMapping("/drivers/online")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<List<DriverLocationVO>> getOnlineDriverLocations() {
        return Result.success(mapService.getOnlineDriverLocations());
    }

    @Operation(summary = "获取附近司机")
    @GetMapping("/drivers/nearby")
    public Result<List<DriverLocationVO>> getNearbyDrivers(
            @RequestParam Double lng,
            @RequestParam Double lat,
            @RequestParam(defaultValue = "5") Double radiusKm) {
        return Result.success(mapService.getNearbyDrivers(lng, lat, radiusKm));
    }

    @Operation(summary = "获取司机当前位置")
    @GetMapping("/driver/{driverId}/location")
    public Result<DriverLocationVO> getDriverLocation(@PathVariable Long driverId) {
        return Result.success(mapService.getDriverLocation(driverId));
    }

    @Operation(summary = "获取订单轨迹")
    @GetMapping("/order/{orderId}/track")
    public Result<List<DriverTrack>> getOrderTrack(@PathVariable Long orderId) {
        return Result.success(mapService.getOrderTrack(orderId));
    }

    @Operation(summary = "获取司机历史轨迹")
    @GetMapping("/driver/{driverId}/track")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<List<DriverTrack>> getDriverTrack(
            @PathVariable Long driverId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.success(mapService.getDriverTrack(driverId, startTime, endTime));
    }

    @Operation(summary = "获取订单热力图")
    @GetMapping("/heatmap")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<List<HeatmapPointVO>> getOrderHeatmap(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.success(mapService.getOrderHeatmap(startTime, endTime));
    }

    @Operation(summary = "获取所有电子围栏")
    @GetMapping("/geofences")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<List<GeofenceVO>> getAllGeofences() {
        return Result.success(mapService.getAllGeofences());
    }

    @Operation(summary = "获取启用的电子围栏")
    @GetMapping("/geofences/active")
    public Result<List<GeofenceVO>> getActiveGeofences() {
        return Result.success(mapService.getActiveGeofences());
    }

    @Operation(summary = "检查点是否在围栏内")
    @GetMapping("/geofences/check")
    public Result<List<GeofenceVO>> checkInGeofence(
            @RequestParam Double lng,
            @RequestParam Double lat) {
        return Result.success(mapService.checkInGeofence(lng, lat));
    }
}
