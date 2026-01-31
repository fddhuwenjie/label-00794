package com.taxi.service;

import com.taxi.common.PageResult;
import com.taxi.dto.OrderCreateDTO;
import com.taxi.dto.OrderQueryDTO;
import com.taxi.vo.OrderVO;

import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService {

    /**
     * 创建订单
     */
    OrderVO create(OrderCreateDTO dto, Long passengerId);

    /**
     * 分页查询订单
     */
    PageResult<OrderVO> page(OrderQueryDTO dto);

    /**
     * 获取订单详情
     */
    OrderVO getById(Long id);

    /**
     * 获取订单详情(按订单号)
     */
    OrderVO getByOrderNo(String orderNo);

    /**
     * 接单
     */
    void accept(Long orderId, Long driverId);

    /**
     * 到达上车点
     */
    void arrive(Long orderId);

    /**
     * 开始行程
     */
    void start(Long orderId);

    /**
     * 完成订单
     */
    void complete(Long orderId);

    /**
     * 取消订单
     */
    void cancel(Long orderId, String reason);

    /**
     * 评价订单
     */
    void rate(Long orderId, Integer rating, String comment);

    /**
     * 获取待接单列表(司机端)
     */
    List<OrderVO> getPendingOrders(Double lng, Double lat, Double radiusKm);

    /**
     * 获取司机当前进行中的订单
     */
    OrderVO getCurrentOrderByDriver(Long driverId);

    /**
     * 获取乘客当前进行中的订单
     */
    OrderVO getCurrentOrderByPassenger(Long passengerId);

    /**
     * 智能派单推荐
     */
    List<OrderVO> getRecommendOrders(Long driverId);

    /**
     * 管理员派单
     */
    void dispatch(Long orderId, Long driverId);

    /**
     * 获取所有待派单订单(管理员)
     */
    List<OrderVO> getAllPendingOrders();

    /**
     * 获取可用司机列表
     */
    List<com.taxi.vo.DriverVO> getAvailableDrivers();
}
