package com.taxi.mapper;

import com.taxi.entity.Geofence;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 电子围栏Mapper接口
 */
@Mapper
public interface GeofenceMapper {

    /** 插入围栏 */
    int insert(Geofence geofence);

    /** 更新围栏 */
    int updateById(Geofence geofence);

    /** 根据ID查询 */
    Geofence selectById(@Param("id") Long id);

    /** 查询所有启用的围栏 */
    List<Geofence> selectAllEnabled();

    /** 分页查询围栏列表 */
    List<Geofence> selectPage(@Param("offset") int offset, @Param("limit") int limit,
                              @Param("name") String name, @Param("type") String type);

    /** 统计总数 */
    long countPage(@Param("name") String name, @Param("type") String type);

    /** 删除围栏 */
    int deleteById(@Param("id") Long id);
}
