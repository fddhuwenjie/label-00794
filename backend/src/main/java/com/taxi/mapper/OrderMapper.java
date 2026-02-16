package com.taxi.mapper;

import com.taxi.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 订单Mapper接口
 */
@Mapper
public interface OrderMapper {

    /** 插入订单 */
    int insert(Order order);

    /** 更新订单 */
    int updateById(Order order);

    /** 根据ID查询 */
    Order selectById(@Param("id") Long id);

    /** 根据订单号查询 */
    Order selectByOrderNo(@Param("orderNo") String orderNo);

    /** 分页查询订单列表 */
    List<Order> selectPage(@Param("offset") int offset, @Param("limit") int limit,
                           @Param("orderNo") String orderNo, @Param("driverId") Long driverId,
                           @Param("passengerId") Long passengerId, @Param("status") String status,
                           @Param("districtCode") String districtCode,
                           @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /** 统计总数 */
    long countPage(@Param("orderNo") String orderNo, @Param("driverId") Long driverId,
                   @Param("passengerId") Long passengerId, @Param("status") String status,
                   @Param("districtCode") String districtCode,
                   @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /** 根据状态查询订单列表 */
    List<Order> selectByStatus(@Param("status") String status, @Param("limit") Integer limit);

    /** 根据司机ID和状态列表查询 */
    List<Order> selectByDriverIdAndStatusIn(@Param("driverId") Long driverId, @Param("statusList") List<String> statusList);

    /** 根据乘客ID和状态列表查询 */
    List<Order> selectByPassengerIdAndStatusIn(@Param("passengerId") Long passengerId, @Param("statusList") List<String> statusList);

    /** 统计司机指定状态的订单数 */
    int countByDriverAndStatus(@Param("driverId") Long driverId, @Param("status") String status);

    /** 统计司机指定时间段的收入 */
    BigDecimal sumFareByDriverAndTime(@Param("driverId") Long driverId,
                                       @Param("startTime") LocalDateTime startTime,
                                       @Param("endTime") LocalDateTime endTime);

    /** 按区域统计订单 */
    List<Map<String, Object>> statisticsByDistrict(@Param("startTime") LocalDateTime startTime,
                                                    @Param("endTime") LocalDateTime endTime);

    /** 统计总订单数 */
    long countTotal();

    /** 统计今日订单数 */
    long countToday();

    /** 统计本月订单数 */
    long countThisMonth();

    /** 统计指定状态订单数 */
    long countByStatus(@Param("status") String status);

    /** 统计今日营收 */
    BigDecimal sumTodayFare();

    /** 统计本月营收 */
    BigDecimal sumThisMonthFare();

    /** 按日期统计订单 */
    List<Map<String, Object>> statisticsByDate(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /** 按月份统计订单 */
    List<Map<String, Object>> statisticsByMonth(@Param("year") int year);
}
