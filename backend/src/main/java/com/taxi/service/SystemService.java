package com.taxi.service;

import com.taxi.dto.GeofenceDTO;
import com.taxi.dto.SystemConfigDTO;
import com.taxi.entity.District;
import com.taxi.entity.SystemConfig;
import com.taxi.vo.GeofenceVO;

import java.util.List;

/**
 * 系统服务接口
 */
public interface SystemService {

    /**
     * 获取所有配置
     */
    List<SystemConfig> getAllConfigs();

    /**
     * 获取配置值
     */
    String getConfigValue(String key);

    /**
     * 保存配置
     */
    void saveConfig(SystemConfigDTO dto);

    /**
     * 批量保存配置
     */
    void saveConfigs(List<SystemConfigDTO> configs);

    /**
     * 获取所有区域
     */
    List<District> getAllDistricts();

    /**
     * 获取子区域
     */
    List<District> getChildDistricts(Long parentId);

    /**
     * 添加电子围栏
     */
    void addGeofence(GeofenceDTO dto);

    /**
     * 更新电子围栏
     */
    void updateGeofence(GeofenceDTO dto);

    /**
     * 删除电子围栏
     */
    void deleteGeofence(Long id);

    /**
     * 更新围栏状态
     */
    void updateGeofenceStatus(Long id, Integer status);
}
