package com.taxi.controller;

import com.taxi.common.PageResult;
import com.taxi.common.Result;
import com.taxi.dto.OrderCreateDTO;
import com.taxi.dto.OrderQueryDTO;
import com.taxi.security.UserDetailsImpl;
import com.taxi.service.OrderService;
import com.taxi.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单控制器
 */
@Tag(name = "订单管理")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "创建订单")
    @PostMapping
    public Result<OrderVO> create(@Validated @RequestBody OrderCreateDTO dto,
                                  @AuthenticationPrincipal UserDetailsImpl user) {
        return Result.success(orderService.create(dto, user.getId()));
    }

    @Operation(summary = "分页查询订单")
    @GetMapping("/page")
    public Result<PageResult<OrderVO>> page(OrderQueryDTO dto) {
        return Result.success(orderService.page(dto));
    }

    @Operation(summary = "获取订单详情")
    @GetMapping("/{id}")
    public Result<OrderVO> getById(@PathVariable Long id) {
        return Result.success(orderService.getById(id));
    }

    @Operation(summary = "根据订单号获取订单")
    @GetMapping("/no/{orderNo}")
    public Result<OrderVO> getByOrderNo(@PathVariable String orderNo) {
        return Result.success(orderService.getByOrderNo(orderNo));
    }

    @Operation(summary = "接单")
    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('DRIVER')")
    public Result<Void> accept(@PathVariable Long id, @AuthenticationPrincipal UserDetailsImpl user) {
        // 需要通过用户ID获取司机ID
        orderService.accept(id, user.getId());
        return Result.success("接单成功", null);
    }

    @Operation(summary = "到达上车点")
    @PostMapping("/{id}/arrive")
    @PreAuthorize("hasRole('DRIVER')")
    public Result<Void> arrive(@PathVariable Long id) {
        orderService.arrive(id);
        return Result.success("已到达", null);
    }

    @Operation(summary = "开始行程")
    @PostMapping("/{id}/start")
    @PreAuthorize("hasRole('DRIVER')")
    public Result<Void> start(@PathVariable Long id) {
        orderService.start(id);
        return Result.success("行程开始", null);
    }

    @Operation(summary = "完成订单")
    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('DRIVER')")
    public Result<Void> complete(@PathVariable Long id) {
        orderService.complete(id);
        return Result.success("订单完成", null);
    }

    @Operation(summary = "取消订单")
    @PostMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @RequestParam(required = false) String reason) {
        orderService.cancel(id, reason);
        return Result.success("订单已取消", null);
    }

    @Operation(summary = "评价订单")
    @PostMapping("/{id}/rate")
    public Result<Void> rate(@PathVariable Long id, 
                             @RequestParam Integer rating, 
                             @RequestParam(required = false) String comment) {
        orderService.rate(id, rating, comment);
        return Result.success("评价成功", null);
    }

    @Operation(summary = "获取待接单列表(司机端)")
    @GetMapping("/pending")
    @PreAuthorize("hasRole('DRIVER')")
    public Result<List<OrderVO>> getPendingOrders(
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) Double lat,
            @RequestParam(defaultValue = "5") Double radiusKm) {
        return Result.success(orderService.getPendingOrders(lng, lat, radiusKm));
    }

    @Operation(summary = "获取司机当前订单")
    @GetMapping("/driver/current")
    @PreAuthorize("hasRole('DRIVER')")
    public Result<OrderVO> getCurrentOrderByDriver(@AuthenticationPrincipal UserDetailsImpl user) {
        return Result.success(orderService.getCurrentOrderByDriver(user.getId()));
    }

    @Operation(summary = "获取乘客当前订单")
    @GetMapping("/passenger/current")
    public Result<OrderVO> getCurrentOrderByPassenger(@AuthenticationPrincipal UserDetailsImpl user) {
        return Result.success(orderService.getCurrentOrderByPassenger(user.getId()));
    }

    @Operation(summary = "智能派单推荐")
    @GetMapping("/recommend")
    @PreAuthorize("hasRole('DRIVER')")
    public Result<List<OrderVO>> getRecommendOrders(@AuthenticationPrincipal UserDetailsImpl user) {
        return Result.success(orderService.getRecommendOrders(user.getId()));
    }

    @Operation(summary = "管理员派单")
    @PostMapping("/{id}/dispatch")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<Void> dispatch(@PathVariable Long id, @RequestParam Long driverId) {
        orderService.dispatch(id, driverId);
        return Result.success("派单成功", null);
    }

    @Operation(summary = "获取待派单订单(管理员)")
    @GetMapping("/pending/all")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<List<OrderVO>> getAllPendingOrders() {
        return Result.success(orderService.getAllPendingOrders());
    }

    @Operation(summary = "获取在线司机列表(管理员)")
    @GetMapping("/drivers/available")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<List<com.taxi.vo.DriverVO>> getAvailableDrivers() {
        return Result.success(orderService.getAvailableDrivers());
    }
}
