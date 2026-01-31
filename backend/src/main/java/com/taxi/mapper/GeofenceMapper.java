package com.taxi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taxi.entity.Geofence;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GeofenceMapper extends BaseMapper<Geofence> {
}
