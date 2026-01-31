package com.taxi.controller;

import com.taxi.common.PageResult;
import com.taxi.common.Result;
import com.taxi.dto.VehicleDTO;
import com.taxi.dto.VehicleQueryDTO;
import com.taxi.service.VehicleService;
import com.taxi.vo.VehicleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 车辆控制器
 */
@Tag(name = "车辆管理")
@RestController
@RequestMapping("/vehicle")
@RequiredArgsConstructor
public class VehicleController {

    private final VehicleService vehicleService;

    @Operation(summary = "分页查询车辆列表")
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<PageResult<VehicleVO>> page(VehicleQueryDTO dto) {
        return Result.success(vehicleService.page(dto));
    }

    @Operation(summary = "获取车辆详情")
    @GetMapping("/{id}")
    public Result<VehicleVO> getById(@PathVariable Long id) {
        return Result.success(vehicleService.getById(id));
    }

    @Operation(summary = "添加车辆")
    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<Void> add(@Validated @RequestBody VehicleDTO dto) {
        vehicleService.add(dto);
        return Result.success("添加成功", null);
    }

    @Operation(summary = "更新车辆")
    @PutMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<Void> update(@Validated @RequestBody VehicleDTO dto) {
        vehicleService.update(dto);
        return Result.success("更新成功", null);
    }

    @Operation(summary = "删除车辆")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<Void> delete(@PathVariable Long id) {
        vehicleService.delete(id);
        return Result.success("删除成功", null);
    }

    @Operation(summary = "绑定司机")
    @PostMapping("/{id}/bind/{driverId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<Void> bindDriver(@PathVariable Long id, @PathVariable Long driverId) {
        vehicleService.bindDriver(id, driverId);
        return Result.success("绑定成功", null);
    }

    @Operation(summary = "解绑司机")
    @PostMapping("/{id}/unbind")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<Void> unbindDriver(@PathVariable Long id) {
        vehicleService.unbindDriver(id);
        return Result.success("解绑成功", null);
    }

    @Operation(summary = "获取可用车辆列表")
    @GetMapping("/available")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<List<VehicleVO>> getAvailableVehicles() {
        return Result.success(vehicleService.getAvailableVehicles());
    }

    @Operation(summary = "根据司机ID获取车辆")
    @GetMapping("/driver/{driverId}")
    public Result<VehicleVO> getByDriverId(@PathVariable Long driverId) {
        return Result.success(vehicleService.getByDriverId(driverId));
    }
}
