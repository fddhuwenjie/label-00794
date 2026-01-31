package com.taxi.controller;

import com.taxi.common.Result;
import com.taxi.security.UserDetailsImpl;
import com.taxi.service.StatisticsService;
import com.taxi.vo.DashboardVO;
import com.taxi.vo.DistrictStatVO;
import com.taxi.vo.DriverIncomeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 统计控制器
 */
@Tag(name = "统计分析")
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final StatisticsService statisticsService;

    @Operation(summary = "获取仪表盘数据")
    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<DashboardVO> getDashboard() {
        return Result.success(statisticsService.getDashboard());
    }

    @Operation(summary = "获取司机收入统计")
    @GetMapping("/driver/income")
    @PreAuthorize("hasRole('DRIVER')")
    public Result<DriverIncomeVO> getDriverIncome(@AuthenticationPrincipal UserDetailsImpl user) {
        return Result.success(statisticsService.getDriverIncome(user.getId()));
    }

    @Operation(summary = "按日统计订单")
    @GetMapping("/orders/daily")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<List<Map<String, Object>>> statisticsByDay(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(statisticsService.statisticsByDay(startDate, endDate));
    }

    @Operation(summary = "按月统计订单")
    @GetMapping("/orders/monthly")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<List<Map<String, Object>>> statisticsByMonth(@RequestParam int year) {
        return Result.success(statisticsService.statisticsByMonth(year));
    }

    @Operation(summary = "按区域统计订单")
    @GetMapping("/orders/district")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<List<DistrictStatVO>> statisticsByDistrict(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(statisticsService.statisticsByDistrict(startDate, endDate));
    }

    @Operation(summary = "获取订单状态统计")
    @GetMapping("/orders/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'COMPANY_ADMIN')")
    public Result<Map<String, Long>> getOrderStatusStats() {
        return Result.success(statisticsService.getOrderStatusStats());
    }
}
