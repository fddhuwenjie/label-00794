package com.taxi.service;

import com.taxi.common.PageResult;
import com.taxi.dto.DriverAuditDTO;
import com.taxi.dto.DriverQueryDTO;
import com.taxi.vo.DriverVO;

import java.util.List;

/**
 * 司机服务接口
 */
public interface DriverService {

    /**
     * 分页查询司机列表
     */
    PageResult<DriverVO> page(DriverQueryDTO dto);

    /**
     * 获取司机详情
     */
    DriverVO getById(Long id);

    /**
     * 根据用户ID获取司机信息
     */
    DriverVO getByUserId(Long userId);

    /**
     * 审核司机
     */
    void audit(DriverAuditDTO dto);

    /**
     * 更新司机工作状态
     */
    void updateWorkStatus(Long driverId, String workStatus);

    /**
     * 获取在线司机列表
     */
    List<DriverVO> getOnlineDrivers();

    /**
     * 获取待审核司机数量
     */
    long countPending();
}
