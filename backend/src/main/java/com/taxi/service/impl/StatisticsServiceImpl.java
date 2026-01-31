package com.taxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taxi.entity.Driver;
import com.taxi.entity.IncomeRecord;
import com.taxi.entity.Order;
import com.taxi.mapper.DriverMapper;
import com.taxi.mapper.IncomeRecordMapper;
import com.taxi.mapper.OrderMapper;
import com.taxi.service.StatisticsService;
import com.taxi.vo.DashboardVO;
import com.taxi.vo.DistrictStatVO;
import com.taxi.vo.DriverIncomeVO;
import lombok.RequiredArgsConstructor;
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
 * 统计服务实现
 */
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final OrderMapper orderMapper;
    private final DriverMapper driverMapper;
    private final IncomeRecordMapper incomeRecordMapper;

    @Override
    public DashboardVO getDashboard() {
        DashboardVO vo = new DashboardVO();
        
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        // 今日订单数
        vo.setTodayOrders(orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .ge(Order::getOrderTime, todayStart)
                        .le(Order::getOrderTime, todayEnd)
                        .eq(Order::getDeleted, 0)
        ));

        // 今日营收
        List<Order> todayCompleted = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .ge(Order::getCompleteTime, todayStart)
                        .le(Order::getCompleteTime, todayEnd)
                        .eq(Order::getStatus, "COMPLETED")
                        .eq(Order::getDeleted, 0)
        );
        vo.setTodayRevenue(todayCompleted.stream()
                .map(Order::getActualFare)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // 在线司机数
        vo.setOnlineDrivers(driverMapper.selectCount(
                new LambdaQueryWrapper<Driver>()
                        .in(Driver::getWorkStatus, Arrays.asList("ONLINE", "BUSY"))
                        .eq(Driver::getAuditStatus, "APPROVED")
                        .eq(Driver::getDeleted, 0)
        ));

        // 待审核司机数
        vo.setPendingDrivers(driverMapper.selectCount(
                new LambdaQueryWrapper<Driver>()
                        .eq(Driver::getAuditStatus, "PENDING")
                        .eq(Driver::getDeleted, 0)
        ));

        // 本月订单数
        vo.setMonthOrders(orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .ge(Order::getOrderTime, monthStart)
                        .eq(Order::getDeleted, 0)
        ));

        // 本月营收
        List<Order> monthCompleted = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .ge(Order::getCompleteTime, monthStart)
                        .eq(Order::getStatus, "COMPLETED")
                        .eq(Order::getDeleted, 0)
        );
        vo.setMonthRevenue(monthCompleted.stream()
                .map(Order::getActualFare)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        // 总订单数
        vo.setTotalOrders(orderMapper.selectCount(
                new LambdaQueryWrapper<Order>().eq(Order::getDeleted, 0)
        ));

        // 总司机数
        vo.setTotalDrivers(driverMapper.selectCount(
                new LambdaQueryWrapper<Driver>().eq(Driver::getDeleted, 0)
        ));

        return vo;
    }

    @Override
    public DriverIncomeVO getDriverIncome(Long driverId) {
        DriverIncomeVO vo = new DriverIncomeVO();
        
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().atTime(LocalTime.MAX);
        LocalDateTime weekStart = LocalDate.now().minusDays(6).atStartOfDay();
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();

        // 今日收入和订单数
        List<IncomeRecord> todayRecords = incomeRecordMapper.selectList(
                new LambdaQueryWrapper<IncomeRecord>()
                        .eq(IncomeRecord::getDriverId, driverId)
                        .ge(IncomeRecord::getCreateTime, todayStart)
                        .le(IncomeRecord::getCreateTime, todayEnd)
        );
        vo.setTodayIncome(todayRecords.stream()
                .map(IncomeRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        vo.setTodayOrders(todayRecords.size());

        // 本周收入和订单数
        List<IncomeRecord> weekRecords = incomeRecordMapper.selectList(
                new LambdaQueryWrapper<IncomeRecord>()
                        .eq(IncomeRecord::getDriverId, driverId)
                        .ge(IncomeRecord::getCreateTime, weekStart)
                        .le(IncomeRecord::getCreateTime, todayEnd)
        );
        vo.setWeekIncome(weekRecords.stream()
                .map(IncomeRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        vo.setWeekOrders(weekRecords.size());

        // 本月收入和订单数
        List<IncomeRecord> monthRecords = incomeRecordMapper.selectList(
                new LambdaQueryWrapper<IncomeRecord>()
                        .eq(IncomeRecord::getDriverId, driverId)
                        .ge(IncomeRecord::getCreateTime, monthStart)
                        .le(IncomeRecord::getCreateTime, todayEnd)
        );
        vo.setMonthIncome(monthRecords.stream()
                .map(IncomeRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        vo.setMonthOrders(monthRecords.size());

        // 每日收入明细(最近7天)
        List<DriverIncomeVO.DailyIncomeVO> dailyIncomes = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.atTime(LocalTime.MAX);
            
            List<IncomeRecord> dayRecords = incomeRecordMapper.selectList(
                    new LambdaQueryWrapper<IncomeRecord>()
                            .eq(IncomeRecord::getDriverId, driverId)
                            .ge(IncomeRecord::getCreateTime, dayStart)
                            .le(IncomeRecord::getCreateTime, dayEnd)
            );
            
            DriverIncomeVO.DailyIncomeVO daily = new DriverIncomeVO.DailyIncomeVO();
            daily.setDate(date.format(formatter));
            daily.setIncome(dayRecords.stream()
                    .map(IncomeRecord::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
            daily.setOrders(dayRecords.size());
            dailyIncomes.add(daily);
        }
        vo.setDailyIncomes(dailyIncomes);

        return vo;
    }

    @Override
    public List<Map<String, Object>> statisticsByDay(LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> result = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            LocalDateTime dayStart = current.atStartOfDay();
            LocalDateTime dayEnd = current.atTime(LocalTime.MAX);
            
            Long orderCount = orderMapper.selectCount(
                    new LambdaQueryWrapper<Order>()
                            .ge(Order::getOrderTime, dayStart)
                            .le(Order::getOrderTime, dayEnd)
                            .eq(Order::getDeleted, 0)
            );
            
            List<Order> completed = orderMapper.selectList(
                    new LambdaQueryWrapper<Order>()
                            .ge(Order::getCompleteTime, dayStart)
                            .le(Order::getCompleteTime, dayEnd)
                            .eq(Order::getStatus, "COMPLETED")
                            .eq(Order::getDeleted, 0)
            );
            
            BigDecimal revenue = completed.stream()
                    .map(Order::getActualFare)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", current.format(formatter));
            dayData.put("orderCount", orderCount);
            dayData.put("revenue", revenue);
            dayData.put("completedCount", completed.size());
            
            result.add(dayData);
            current = current.plusDays(1);
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> statisticsByMonth(int year) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (int month = 1; month <= 12; month++) {
            LocalDate monthStart = LocalDate.of(year, month, 1);
            LocalDate monthEnd = monthStart.plusMonths(1).minusDays(1);
            LocalDateTime start = monthStart.atStartOfDay();
            LocalDateTime end = monthEnd.atTime(LocalTime.MAX);
            
            Long orderCount = orderMapper.selectCount(
                    new LambdaQueryWrapper<Order>()
                            .ge(Order::getOrderTime, start)
                            .le(Order::getOrderTime, end)
                            .eq(Order::getDeleted, 0)
            );
            
            List<Order> completed = orderMapper.selectList(
                    new LambdaQueryWrapper<Order>()
                            .ge(Order::getCompleteTime, start)
                            .le(Order::getCompleteTime, end)
                            .eq(Order::getStatus, "COMPLETED")
                            .eq(Order::getDeleted, 0)
            );
            
            BigDecimal revenue = completed.stream()
                    .map(Order::getActualFare)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", month + "月");
            monthData.put("orderCount", orderCount);
            monthData.put("revenue", revenue);
            monthData.put("completedCount", completed.size());
            
            result.add(monthData);
        }
        
        return result;
    }

    @Override
    public List<DistrictStatVO> statisticsByDistrict(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);
        
        List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                        .ge(Order::getCompleteTime, start)
                        .le(Order::getCompleteTime, end)
                        .eq(Order::getStatus, "COMPLETED")
                        .eq(Order::getDeleted, 0)
                        .isNotNull(Order::getDistrictCode)
        );
        
        Map<String, List<Order>> grouped = orders.stream()
                .collect(Collectors.groupingBy(o -> 
                        o.getDistrictCode() != null ? o.getDistrictCode() : "unknown"));
        
        return grouped.entrySet().stream()
                .map(entry -> {
                    DistrictStatVO vo = new DistrictStatVO();
                    vo.setDistrictCode(entry.getKey());
                    vo.setDistrictName(entry.getValue().get(0).getDistrictName());
                    vo.setOrderCount((long) entry.getValue().size());
                    
                    BigDecimal totalFare = entry.getValue().stream()
                            .map(Order::getActualFare)
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    vo.setTotalFare(totalFare);
                    
                    if (entry.getValue().size() > 0) {
                        vo.setAvgFare(totalFare.divide(
                                new BigDecimal(entry.getValue().size()), 2, RoundingMode.HALF_UP));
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
            Long count = orderMapper.selectCount(
                    new LambdaQueryWrapper<Order>()
                            .eq(Order::getStatus, status)
                            .eq(Order::getDeleted, 0)
            );
            stats.put(status, count);
        }
        
        return stats;
    }
}
