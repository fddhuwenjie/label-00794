package com.taxi.mapper;

import com.taxi.entity.District;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 行政区域Mapper接口
 */
@Mapper
public interface DistrictMapper {

    /** 根据ID查询 */
    District selectById(@Param("id") Long id);

    /** 根据编码查询 */
    District selectByCode(@Param("code") String code);

    /** 查询所有区域 */
    List<District> selectAll();

    /** 根据父级ID查询 */
    List<District> selectByParentId(@Param("parentId") Long parentId);

    /** 根据级别查询 */
    List<District> selectByLevel(@Param("level") Integer level);
}
