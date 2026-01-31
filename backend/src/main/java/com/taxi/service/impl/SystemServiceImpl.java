package com.taxi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taxi.dto.GeofenceDTO;
import com.taxi.dto.SystemConfigDTO;
import com.taxi.entity.District;
import com.taxi.entity.Geofence;
import com.taxi.entity.SystemConfig;
import com.taxi.exception.BusinessException;
import com.taxi.mapper.DistrictMapper;
import com.taxi.mapper.GeofenceMapper;
import com.taxi.mapper.SystemConfigMapper;
import com.taxi.service.SystemService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 系统服务实现
 */
@Service
@RequiredArgsConstructor
public class SystemServiceImpl implements SystemService {

    private final SystemConfigMapper systemConfigMapper;
    private final DistrictMapper districtMapper;
    private final GeofenceMapper geofenceMapper;

    @Override
    public List<SystemConfig> getAllConfigs() {
        return systemConfigMapper.selectList(null);
    }

    @Override
    public String getConfigValue(String key) {
        SystemConfig config = systemConfigMapper.selectOne(
                new LambdaQueryWrapper<SystemConfig>()
                        .eq(SystemConfig::getConfigKey, key)
        );
        return config != null ? config.getConfigValue() : null;
    }

    @Override
    @Transactional
    public void saveConfig(SystemConfigDTO dto) {
        SystemConfig existing = systemConfigMapper.selectOne(
                new LambdaQueryWrapper<SystemConfig>()
                        .eq(SystemConfig::getConfigKey, dto.getConfigKey())
        );

        if (existing != null) {
            existing.setConfigValue(dto.getConfigValue());
            existing.setDescription(dto.getDescription());
            existing.setConfigType(dto.getConfigType());
            systemConfigMapper.updateById(existing);
        } else {
            SystemConfig config = new SystemConfig();
            BeanUtils.copyProperties(dto, config);
            systemConfigMapper.insert(config);
        }
    }

    @Override
    @Transactional
    public void saveConfigs(List<SystemConfigDTO> configs) {
        for (SystemConfigDTO dto : configs) {
            saveConfig(dto);
        }
    }

    @Override
    public List<District> getAllDistricts() {
        return districtMapper.selectList(
                new LambdaQueryWrapper<District>()
                        .orderByAsc(District::getSort)
        );
    }

    @Override
    public List<District> getChildDistricts(Long parentId) {
        return districtMapper.selectList(
                new LambdaQueryWrapper<District>()
                        .eq(District::getParentId, parentId)
                        .orderByAsc(District::getSort)
        );
    }

    @Override
    @Transactional
    public void addGeofence(GeofenceDTO dto) {
        Geofence geofence = new Geofence();
        BeanUtils.copyProperties(dto, geofence);
        geofence.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        geofenceMapper.insert(geofence);
    }

    @Override
    @Transactional
    public void updateGeofence(GeofenceDTO dto) {
        Geofence geofence = geofenceMapper.selectById(dto.getId());
        if (geofence == null) {
            throw new BusinessException("围栏不存在");
        }
        BeanUtils.copyProperties(dto, geofence);
        geofenceMapper.updateById(geofence);
    }

    @Override
    @Transactional
    public void deleteGeofence(Long id) {
        geofenceMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateGeofenceStatus(Long id, Integer status) {
        Geofence geofence = geofenceMapper.selectById(id);
        if (geofence == null) {
            throw new BusinessException("围栏不存在");
        }
        geofence.setStatus(status);
        geofenceMapper.updateById(geofence);
    }
}
