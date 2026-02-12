package com.taxi.mapper;

import com.taxi.entity.IncomeRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 收入记录Mapper接口
 */
@Mapper
public interface IncomeRecordMapper {

    /** 插入收入记录 */
    int insert(IncomeRecord record);

    /** 根据司机ID查询收入记录 */
    List<IncomeRecord> selectByDriverId(@Param("driverId") Long driverId,
                                         @Param("offset") int offset, @Param("limit") int limit);

    /** 统计司机指定时间段的收入 */
    BigDecimal sumByDriverAndTime(@Param("driverId") Long driverId,
                                   @Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime);
}
