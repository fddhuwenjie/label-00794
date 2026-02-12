package com.taxi.mapper;

import com.taxi.entity.DriverTrack;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 司机轨迹Mapper接口
 */
@Mapper
public interface DriverTrackMapper {

    /** 插入轨迹 */
    int insert(DriverTrack track);

    /** 批量插入轨迹 */
    int batchInsert(@Param("list") List<DriverTrack> tracks);

    /** 根据订单ID查询轨迹 */
    List<DriverTrack> selectByOrderId(@Param("orderId") Long orderId);

    /** 根据司机ID和时间范围查询轨迹 */
    List<DriverTrack> selectByDriverIdAndTime(@Param("driverId") Long driverId,
                                               @Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime);
}
