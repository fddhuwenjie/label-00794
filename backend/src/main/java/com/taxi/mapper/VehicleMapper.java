package com.taxi.mapper;

import com.taxi.entity.Vehicle;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 车辆Mapper接口
 */
@Mapper
public interface VehicleMapper {

    /** 插入车辆 */
    int insert(Vehicle vehicle);

    /** 更新车辆 */
    int updateById(Vehicle vehicle);

    /** 根据ID查询 */
    Vehicle selectById(@Param("id") Long id);

    /** 根据车牌号查询 */
    Vehicle selectByPlateNo(@Param("plateNo") String plateNo);

    /** 根据司机ID查询 */
    Vehicle selectByDriverId(@Param("driverId") Long driverId);

    /** 分页查询车辆列表 */
    List<Vehicle> selectPage(@Param("offset") int offset, @Param("limit") int limit,
                             @Param("plateNo") String plateNo, @Param("brand") String brand,
                             @Param("status") String status, @Param("driverId") Long driverId);

    /** 统计总数 */
    long countPage(@Param("plateNo") String plateNo, @Param("brand") String brand,
                   @Param("status") String status, @Param("driverId") Long driverId);

    /** 逻辑删除 */
    int deleteById(@Param("id") Long id);

    /** 统计总车辆数 */
    long countTotal();
}
