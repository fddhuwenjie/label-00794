package com.taxi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taxi.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Select("SELECT COUNT(*) FROM `order` WHERE driver_id = #{driverId} AND status = #{status} AND deleted = 0")
    int countByDriverAndStatus(@Param("driverId") Long driverId, @Param("status") String status);

    @Select("SELECT COALESCE(SUM(actual_fare), 0) FROM `order` WHERE driver_id = #{driverId} " +
            "AND status = 'COMPLETED' AND complete_time BETWEEN #{startTime} AND #{endTime} AND deleted = 0")
    BigDecimal sumFareByDriverAndTime(@Param("driverId") Long driverId, 
                                       @Param("startTime") LocalDateTime startTime, 
                                       @Param("endTime") LocalDateTime endTime);

    @Select("SELECT district_name, COUNT(*) as count, COALESCE(SUM(actual_fare), 0) as total_fare " +
            "FROM `order` WHERE status = 'COMPLETED' AND complete_time BETWEEN #{startTime} AND #{endTime} " +
            "AND deleted = 0 GROUP BY district_code, district_name")
    List<Map<String, Object>> statisticsByDistrict(@Param("startTime") LocalDateTime startTime, 
                                                    @Param("endTime") LocalDateTime endTime);
}
