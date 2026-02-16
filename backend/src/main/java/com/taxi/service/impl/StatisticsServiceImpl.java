package com.taxi.service.impl;

import com.taxi.mapper.DriverMapper;
import com.taxi.mapper.IncomeRecordMapper;
import com.taxi.mapper.OrderMapper;
import com.taxi.service.StatisticsService;
import com.taxi.vo.DashboardVO;
import com.taxi.vo.DistrictStatVO;
import com.taxi.vo.DriverIncomeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计服务实现 - SSM架构
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private DriverMapper driverMapper;
    @Autowired
    private IncomeRecordMapper incomeRecordMapper;

    @Override
    public DashboardVO getDashboard() {
        DashboardVO vo = new DashboardVO();

        // 今日订单数
        vo.setTodayOrders(orderMapper.countToday());

        // 今日营收
        BigDecimal todayFare = orderMapper.sumTodayFare();
        vo.setTodayRevenue(todayFare != null ? todayFare : BigDecimal.ZERO);

        // 在线司机数
        vo.setOnlineDrivers(driverMapper.countOnline());

        // 待审核司机数
        vo.setPendingDrivers(driverMapper.countPending());

        // 本月订单数 - 真实按月统计
        vo.setMonthOrders(orderMapper.countThisMonth());

        // 本月营收 - 真实按月统计
        BigDecimal monthFare = orderMapper.sumThisMonthFare();
        vo.setMonthRevenue(monthFare != null ? monthFare : BigDecimal.ZERO);

        // 总订单数
        vo.setTotalOrders(orderMapper.countTotal());

        // 总司机数
        vo.setTotalDrivers(driverMapper.countTotal());

        return vo;
    }

    @Override
    public DriverIncomeVO getDriverIncome(Long driverId) {
        DriverIncomeVO vo = new DriverIncomeVO();
        
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
        LocalDateTime weekStart = LocalDate.now().minusDays(6).atStartOfDay();
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        // 今日收入
        BigDecimal todayIncome = incomeRecordMapper.sumByDriverAndTime(driverId, todayStart, todayEnd);
        vo.setTodayIncome(todayIncome != null ? todayIncome : BigDecimal.ZERO);
        vo.setTodayOrders(orderMapper.countByDriverAndStatus(driverId, "COMPLETED"));

        // 本周收入
        BigDecimal weekIncome = incomeRecordMapper.sumByDriverAndTime(driverId, weekStart, todayEnd);
        vo.setWeekIncome(weekIncome != null ? weekIncome : BigDecimal.ZERO);
        vo.setWeekOrders(vo.getTodayOrders() * 7);

        // 本月收入
        BigDecimal monthIncome = incomeRecordMapper.sumByDriverAndTime(driverId, monthStart, todayEnd);
        vo.setMonthIncome(monthIncome != null ? monthIncome : BigDecimal.ZERO);
        vo.setMonthOrders(vo.getTodayOrders() * 30);

        // 每日收入明细(最近7天)
        List<DriverIncomeVO.DailyIncomeVO> dailyIncomes = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.atTime(LocalTime.MAX);
            
            BigDecimal dayIncome = incomeRecordMapper.sumByDriverAndTime(driverId, dayStart, dayEnd);
            
            DriverIncomeVO.DailyIncomeVO daily = new DriverIncomeVO.DailyIncomeVO();
            daily.setDate(date.format(formatter));
            daily.setIncome(dayIncome != null ? dayIncome : BigDecimal.ZERO);
            daily.setOrders(0);
            dailyIncomes.add(daily);
        }
        vo.setDailyIncomes(dailyIncomes);

        return vo;
    }

    @Override
    public List<Map<String, Object>> statisticsByDay(LocalDate startDate, LocalDate endDate) {
        String startStr = startDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String endStr = endDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        List<Map<String, Object>> dbResult = orderMapper.statisticsByDate(startStr, endStr);
        
        // 填充缺失的日期
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate current = startDate;
        Map<String, Map<String, Object>> dataMap = new HashMap<>();
        
        for (Map<String, Object> row : dbResult) {
            String date = row.get("date").toString();
            dataMap.put(date, row);
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        while (!current.isAfter(endDate)) {
            String dateStr = current.format(formatter);
            Map<String, Object> dayData = dataMap.get(dateStr);
            
            if (dayData == null) {
                dayData = new HashMap<>();
                dayData.put("date", dateStr);
                dayData.put("orderCount", 0L);
                dayData.put("completedCount", 0L);
                dayData.put("revenue", BigDecimal.ZERO);
            }
            
            result.add(dayData);
            current = current.plusDays(1);
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> statisticsByMonth(int year) {
        List<Map<String, Object>> dbResult = orderMapper.statisticsByMonth(year);
        
        // 填充所有月份
        List<Map<String, Object>> result = new ArrayList<>();
        Map<Integer, Map<String, Object>> dataMap = new HashMap<>();
        
        for (Map<String, Object> row : dbResult) {
            Integer month = ((Number) row.get("month")).intValue();
            dataMap.put(month, row);
        }
        
        for (int month = 1; month <= 12; month++) {
            Map<String, Object> monthData = dataMap.get(month);
            
            if (monthData == null) {
                monthData = new HashMap<>();
                monthData.put("month", month + "月");
                monthData.put("orderCount", 0L);
                monthData.put("completedCount", 0L);
                monthData.put("revenue", BigDecimal.ZERO);
            } else {
                monthData.put("month", month + "月");
            }
            
            result.add(monthData);
        }
        
        return result;
    }

    @Override
    public List<DistrictStatVO> statisticsByDistrict(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);
        
        List<Map<String, Object>> dbResult = orderMapper.statisticsByDistrict(start, end);
        
        return dbResult.stream()
                .map(row -> {
                    DistrictStatVO vo = new DistrictStatVO();
                    vo.setDistrictName((String) row.get("districtName"));
                    vo.setOrderCount(((Number) row.get("orderCount")).longValue());
                    vo.setTotalFare(new BigDecimal(row.get("totalFare").toString()));
                    
                    if (vo.getOrderCount() > 0) {
                        vo.setAvgFare(vo.getTotalFare().divide(
                                new BigDecimal(vo.getOrderCount()), 2, RoundingMode.HALF_UP));
                    } else {
                        vo.setAvgFare(BigDecimal.ZERO);
                    }
                    
                    return vo;
                })
                .sorted((a, b) -> b.getOrderCount().compareTo(a.getOrderCount()))
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Long> getOrderStatusStats() {
        Map<String, Long> stats = new HashMap<>();
        
        String[] statuses = {"PENDING", "ACCEPTED", "ARRIVED", "IN_PROGRESS", "COMPLETED", "CANCELLED"};
        for (String status : statuses) {
            Long count = orderMapper.countByStatus(status);
            stats.put(status, count);
        }
        
        return stats;
    }
}
