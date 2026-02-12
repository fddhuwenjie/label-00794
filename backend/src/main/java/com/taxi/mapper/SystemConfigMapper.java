package com.taxi.mapper;

import com.taxi.entity.SystemConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统配置Mapper接口
 */
@Mapper
public interface SystemConfigMapper {

    /** 插入配置 */
    int insert(SystemConfig config);

    /** 更新配置 */
    int updateById(SystemConfig config);

    /** 根据ID查询 */
    SystemConfig selectById(@Param("id") Long id);

    /** 根据配置键查询 */
    SystemConfig selectByKey(@Param("configKey") String configKey);

    /** 查询所有配置 */
    List<SystemConfig> selectAll();

    /** 根据配置键更新值 */
    int updateValueByKey(@Param("configKey") String configKey, @Param("configValue") String configValue);
}
