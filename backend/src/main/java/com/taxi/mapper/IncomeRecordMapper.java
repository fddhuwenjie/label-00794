package com.taxi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taxi.entity.IncomeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Mapper
public interface IncomeRecordMapper extends BaseMapper<IncomeRecord> {

    @Select("SELECT COALESCE(SUM(amount), 0) FROM income_record " +
            "WHERE driver_id = #{driverId} AND create_time BETWEEN #{startTime} AND #{endTime}")
    BigDecimal sumByDriverAndTime(@Param("driverId") Long driverId, 
                                   @Param("startTime") LocalDateTime startTime, 
                                   @Param("endTime") LocalDateTime endTime);
}
