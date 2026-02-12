package com.taxi.mapper;

import com.taxi.entity.DriverLocation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 司机位置Mapper接口
 */
@Mapper
public interface DriverLocationMapper {

    /** 插入或更新位置 */
    int insertOrUpdate(DriverLocation location);

    /** 根据司机ID查询 */
    DriverLocation selectByDriverId(@Param("driverId") Long driverId);

    /** 查询所有在线司机位置 */
    List<DriverLocation> selectAllOnline();

    /** 删除司机位置 */
    int deleteByDriverId(@Param("driverId") Long driverId);
}
