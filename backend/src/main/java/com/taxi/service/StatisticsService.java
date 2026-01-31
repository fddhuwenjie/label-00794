package com.taxi.service;

import com.taxi.vo.DashboardVO;
import com.taxi.vo.DistrictStatVO;
import com.taxi.vo.DriverIncomeVO;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 统计服务接口
 */
public interface StatisticsService {

    /**
     * 获取仪表盘数据
     */
    DashboardVO getDashboard();

    /**
     * 获取司机收入统计
     */
    DriverIncomeVO getDriverIncome(Long driverId);

    /**
     * 按日统计订单
     */
    List<Map<String, Object>> statisticsByDay(LocalDate startDate, LocalDate endDate);

    /**
     * 按月统计订单
     */
    List<Map<String, Object>> statisticsByMonth(int year);

    /**
     * 按区域统计订单
     */
    List<DistrictStatVO> statisticsByDistrict(LocalDate startDate, LocalDate endDate);

    /**
     * 获取订单状态统计
     */
    Map<String, Long> getOrderStatusStats();
}
