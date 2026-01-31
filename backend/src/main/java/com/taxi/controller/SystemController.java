package com.taxi.controller;

import com.taxi.common.Result;
import com.taxi.dto.GeofenceDTO;
import com.taxi.dto.SystemConfigDTO;
import com.taxi.entity.District;
import com.taxi.entity.SystemConfig;
import com.taxi.service.SystemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 系统控制器
 */
@Tag(name = "系统管理")
@RestController
@RequestMapping("/system")
@RequiredArgsConstructor
public class SystemController {

    private final SystemService systemService;

    @Operation(summary = "获取所有配置")
    @GetMapping("/configs")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<List<SystemConfig>> getAllConfigs() {
        return Result.success(systemService.getAllConfigs());
    }

    @Operation(summary = "获取配置值")
    @GetMapping("/config/{key}")
    public Result<String> getConfigValue(@PathVariable String key) {
        return Result.success(systemService.getConfigValue(key));
    }

    @Operation(summary = "保存配置")
    @PostMapping("/config")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Result<Void> saveConfig(@Validated @RequestBody SystemConfigDTO dto) {
        systemService.saveConfig(dto);
        return Result.success("保存成功", null);
    }

    @Operation(summary = "批量保存配置")
    @PostMapping("/configs")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public Result<Void> saveConfigs(@RequestBody List<SystemConfigDTO> configs) {
        systemService.saveConfigs(configs);
        return Result.success("保存成功", null);
    }

    @Operation(summary = "获取所有区域")
    @GetMapping("/districts")
    public Result<List<District>> getAllDistricts() {
        return Result.success(systemService.getAllDistricts());
    }

    @Operation(summary = "获取子区域")
    @GetMapping("/districts/{parentId}/children")
    public Result<List<District>> getChildDistricts(@PathVariable Long parentId) {
        return Result.success(systemService.getChildDistricts(parentId));
    }

    @Operation(summary = "添加电子围栏")
    @PostMapping("/geofence")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<Void> addGeofence(@Validated @RequestBody GeofenceDTO dto) {
        systemService.addGeofence(dto);
        return Result.success("添加成功", null);
    }

    @Operation(summary = "更新电子围栏")
    @PutMapping("/geofence")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<Void> updateGeofence(@Validated @RequestBody GeofenceDTO dto) {
        systemService.updateGeofence(dto);
        return Result.success("更新成功", null);
    }

    @Operation(summary = "删除电子围栏")
    @DeleteMapping("/geofence/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<Void> deleteGeofence(@PathVariable Long id) {
        systemService.deleteGeofence(id);
        return Result.success("删除成功", null);
    }

    @Operation(summary = "更新围栏状态")
    @PutMapping("/geofence/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<Void> updateGeofenceStatus(@PathVariable Long id, @RequestParam Integer status) {
        systemService.updateGeofenceStatus(id, status);
        return Result.success();
    }
}
