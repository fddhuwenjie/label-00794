package com.taxi.controller;

import com.taxi.common.PageResult;
import com.taxi.common.Result;
import com.taxi.dto.DriverAuditDTO;
import com.taxi.dto.DriverQueryDTO;
import com.taxi.service.DriverService;
import com.taxi.vo.DriverVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 司机控制器
 */
@Tag(name = "司机管理")
@RestController
@RequestMapping("/driver")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @Operation(summary = "分页查询司机列表")
    @GetMapping("/page")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<PageResult<DriverVO>> page(DriverQueryDTO dto) {
        return Result.success(driverService.page(dto));
    }

    @Operation(summary = "获取司机详情")
    @GetMapping("/{id}")
    public Result<DriverVO> getById(@PathVariable Long id) {
        return Result.success(driverService.getById(id));
    }

    @Operation(summary = "根据用户ID获取司机信息")
    @GetMapping("/user/{userId}")
    public Result<DriverVO> getByUserId(@PathVariable Long userId) {
        return Result.success(driverService.getByUserId(userId));
    }

    @Operation(summary = "审核司机")
    @PostMapping("/audit")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<Void> audit(@Validated @RequestBody DriverAuditDTO dto) {
        driverService.audit(dto);
        return Result.success("审核成功", null);
    }

    @Operation(summary = "更新工作状态")
    @PutMapping("/{id}/status")
    public Result<Void> updateWorkStatus(@PathVariable Long id, @RequestParam String workStatus) {
        driverService.updateWorkStatus(id, workStatus);
        return Result.success();
    }

    @Operation(summary = "获取在线司机列表")
    @GetMapping("/online")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<List<DriverVO>> getOnlineDrivers() {
        return Result.success(driverService.getOnlineDrivers());
    }

    @Operation(summary = "获取待审核司机数量")
    @GetMapping("/pending/count")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<Long> countPending() {
        return Result.success(driverService.countPending());
    }
}
