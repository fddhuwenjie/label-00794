package com.taxi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taxi.entity.DriverLocation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DriverLocationMapper extends BaseMapper<DriverLocation> {

    @Select("SELECT dl.*, d.name as driver_name, d.phone as driver_phone, d.work_status " +
            "FROM driver_location dl " +
            "JOIN driver d ON dl.driver_id = d.id " +
            "WHERE d.work_status = 'ONLINE' AND d.audit_status = 'APPROVED' AND d.deleted = 0")
    List<DriverLocation> findOnlineDriverLocations();

    @Select("SELECT dl.* FROM driver_location dl " +
            "JOIN driver d ON dl.driver_id = d.id " +
            "WHERE d.work_status = 'ONLINE' AND d.audit_status = 'APPROVED' AND d.deleted = 0 " +
            "AND (6371 * acos(cos(radians(#{lat})) * cos(radians(dl.lat)) * cos(radians(dl.lng) - radians(#{lng})) " +
            "+ sin(radians(#{lat})) * sin(radians(dl.lat)))) <= #{radiusKm} " +
            "ORDER BY (6371 * acos(cos(radians(#{lat})) * cos(radians(dl.lat)) * cos(radians(dl.lng) - radians(#{lng})) " +
            "+ sin(radians(#{lat})) * sin(radians(dl.lat)))) ASC")
    List<DriverLocation> findNearbyDrivers(@Param("lng") Double lng, @Param("lat") Double lat, @Param("radiusKm") Double radiusKm);
}
