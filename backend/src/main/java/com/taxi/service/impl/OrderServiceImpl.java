package com.taxi.service.impl;

import cn.hutool.core.util.IdUtil;
import com.taxi.common.PageResult;
import com.taxi.dto.OrderCreateDTO;
import com.taxi.dto.OrderQueryDTO;
import com.taxi.entity.*;
import com.taxi.exception.BusinessException;
import com.taxi.mapper.*;
import com.taxi.service.OrderService;
import com.taxi.vo.DriverVO;
import com.taxi.vo.OrderVO;
import com.taxi.vo.VehicleVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单服务实现 - SSM架构
 */
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private DriverMapper driverMapper;
    @Autowired
    private VehicleMapper vehicleMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private IncomeRecordMapper incomeRecordMapper;
    @Autowired
    private SystemConfigMapper systemConfigMapper;

    private static final Map<String, String> STATUS_MAP = new HashMap<>();
    static {
        STATUS_MAP.put("PENDING", "待接单");
        STATUS_MAP.put("ACCEPTED", "已接单");
        STATUS_MAP.put("ARRIVED", "已到达");
        STATUS_MAP.put("IN_PROGRESS", "行程中");
        STATUS_MAP.put("COMPLETED", "已完成");
        STATUS_MAP.put("CANCELLED", "已取消");
    }

    @Override
    @Transactional
    public OrderVO create(OrderCreateDTO dto, Long passengerId) {
        Order order = new Order();
        BeanUtils.copyProperties(dto, order);
        
        // 生成订单号
        String orderNo = "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) 
                + IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();
        order.setOrderNo(orderNo);
        order.setPassengerId(passengerId);
        order.setStatus("PENDING");
        order.setOrderTime(LocalDateTime.now());
        order.setDeleted(0);
        
        // 计算预估距离和费用
        BigDecimal distance = calculateDistance(
                dto.getStartLng().doubleValue(), dto.getStartLat().doubleValue(),
                dto.getEndLng().doubleValue(), dto.getEndLat().doubleValue()
        );
        order.setEstimatedDistance(distance);
        order.setEstimatedFare(calculateFare(distance));
        
        orderMapper.insert(order);
        
        return convertToVO(order);
    }

    @Override
    public PageResult<OrderVO> page(OrderQueryDTO dto) {
        int offset = (dto.getPageNum() - 1) * dto.getPageSize();
        
        List<Order> orders = orderMapper.selectPage(offset, dto.getPageSize(),
                dto.getOrderNo(), dto.getDriverId(), dto.getPassengerId(),
                dto.getStatus(), dto.getDistrictCode(), dto.getStartTime(), dto.getEndTime());
        
        long total = orderMapper.countPage(dto.getOrderNo(), dto.getDriverId(), dto.getPassengerId(),
                dto.getStatus(), dto.getDistrictCode(), dto.getStartTime(), dto.getEndTime());
        
        List<OrderVO> records = orders.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(records, total, dto.getPageSize(), dto.getPageNum());
    }

    @Override
    public OrderVO getById(Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }
        return convertToVO(order);
    }

    @Override
    public OrderVO getByOrderNo(String orderNo) {
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return convertToVO(order);
    }

    @Override
    @Transactional
    public void accept(Long orderId, Long userId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }
        
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("订单状态不正确");
        }
        
        // 通过用户ID获取司机ID
        Driver driver = driverMapper.selectByUserId(userId);
        if (driver == null || !"APPROVED".equals(driver.getAuditStatus())) {
            throw new BusinessException("司机不存在或未通过审核");
        }
        
        Long driverId = driver.getId();
        
        // 获取司机绑定的车辆
        Vehicle vehicle = vehicleMapper.selectByDriverId(driverId);
        
        order.setDriverId(driverId);
        if (vehicle != null) {
            order.setVehicleId(vehicle.getId());
        }
        order.setStatus("ACCEPTED");
        order.setAcceptTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
        
        // 更新司机状态为营运中
        driver.setWorkStatus("BUSY");
        driverMapper.updateById(driver);
    }

    @Override
    @Transactional
    public void arrive(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }
        
        if (!"ACCEPTED".equals(order.getStatus())) {
            throw new BusinessException("订单状态不正确");
        }
        
        order.setStatus("ARRIVED");
        order.setArriveTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void start(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }
        
        if (!"ARRIVED".equals(order.getStatus())) {
            throw new BusinessException("订单状态不正确");
        }
        
        order.setStatus("IN_PROGRESS");
        order.setStartTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
    }

    @Override
    @Transactional
    public void complete(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }
        
        if (!"IN_PROGRESS".equals(order.getStatus())) {
            throw new BusinessException("订单状态不正确");
        }
        
        // 设置实际距离和费用(简化处理，使用预估值)
        order.setActualDistance(order.getEstimatedDistance());
        order.setActualFare(order.getEstimatedFare());
        order.setStatus("COMPLETED");
        order.setCompleteTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
        
        // 更新司机状态为在线
        if (order.getDriverId() != null) {
            Driver driver = driverMapper.selectById(order.getDriverId());
            if (driver != null) {
                driver.setWorkStatus("ONLINE");
                driver.setTotalOrders(driver.getTotalOrders() + 1);
                driverMapper.updateById(driver);
                
                // 创建收入记录
                BigDecimal commissionRate = getConfigValue("DRIVER_COMMISSION_RATE", new BigDecimal("0.8"));
                BigDecimal income = order.getActualFare().multiply(commissionRate).setScale(2, RoundingMode.HALF_UP);
                
                IncomeRecord record = new IncomeRecord();
                record.setDriverId(order.getDriverId());
                record.setOrderId(order.getId());
                record.setAmount(income);
                record.setType("ORDER");
                record.setRemark("订单收入");
                incomeRecordMapper.insert(record);
            }
        }
    }

    @Override
    @Transactional
    public void cancel(Long orderId, String reason) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }
        
        if ("COMPLETED".equals(order.getStatus()) || "CANCELLED".equals(order.getStatus())) {
            throw new BusinessException("订单状态不正确");
        }
        
        order.setStatus("CANCELLED");
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(reason);
        
        orderMapper.updateById(order);
        
        // 如果已接单，恢复司机状态
        if (order.getDriverId() != null) {
            Driver driver = driverMapper.selectById(order.getDriverId());
            if (driver != null) {
                driver.setWorkStatus("ONLINE");
                driverMapper.updateById(driver);
            }
        }
    }

    @Override
    @Transactional
    public void rate(Long orderId, Integer rating, String comment) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }
        
        if (!"COMPLETED".equals(order.getStatus())) {
            throw new BusinessException("只能评价已完成的订单");
        }
        
        if (order.getPassengerRating() != null) {
            throw new BusinessException("订单已评价");
        }
        
        order.setPassengerRating(rating);
        order.setPassengerComment(comment);
        orderMapper.updateById(order);
        
        // 更新司机评分(简化处理)
        if (order.getDriverId() != null) {
            Driver driver = driverMapper.selectById(order.getDriverId());
            if (driver != null) {
                // 计算平均评分
                BigDecimal newRating = driver.getRating()
                        .multiply(new BigDecimal(driver.getTotalOrders() - 1))
                        .add(new BigDecimal(rating))
                        .divide(new BigDecimal(driver.getTotalOrders()), 1, RoundingMode.HALF_UP);
                driver.setRating(newRating);
                driverMapper.updateById(driver);
            }
        }
    }

    @Override
    public List<OrderVO> getPendingOrders(Double lng, Double lat, Double radiusKm) {
        // 简化实现：获取所有待接单订单
        List<Order> orders = orderMapper.selectByStatus("PENDING", 20);
        
        return orders.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public OrderVO getCurrentOrderByDriver(Long driverId) {
        List<String> statusList = Arrays.asList("ACCEPTED", "ARRIVED", "IN_PROGRESS");
        List<Order> orders = orderMapper.selectByDriverIdAndStatusIn(driverId, statusList);
        
        if (orders == null || orders.isEmpty()) {
            return null;
        }
        return convertToVO(orders.get(0));
    }

    @Override
    public OrderVO getCurrentOrderByPassenger(Long passengerId) {
        List<String> statusList = Arrays.asList("PENDING", "ACCEPTED", "ARRIVED", "IN_PROGRESS");
        List<Order> orders = orderMapper.selectByPassengerIdAndStatusIn(passengerId, statusList);
        
        if (orders == null || orders.isEmpty()) {
            return null;
        }
        return convertToVO(orders.get(0));
    }

    @Override
    public List<OrderVO> getRecommendOrders(Long driverId) {
        // 智能派单推荐：获取司机附近的待接单订单
        List<Order> orders = orderMapper.selectByStatus("PENDING", 10);
        
        return orders.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void dispatch(Long orderId, Long driverId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeleted() == 1) {
            throw new BusinessException("订单不存在");
        }
        
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("订单已被接单或已取消");
        }
        
        Driver driver = driverMapper.selectById(driverId);
        if (driver == null) {
            throw new BusinessException("司机不存在");
        }
        
        if (!"APPROVED".equals(driver.getAuditStatus())) {
            throw new BusinessException("司机未通过审核");
        }
        
        if ("BUSY".equals(driver.getWorkStatus())) {
            throw new BusinessException("司机正在接单中");
        }
        
        // 获取司机绑定的车辆
        Vehicle vehicle = vehicleMapper.selectByDriverId(driverId);
        
        order.setDriverId(driverId);
        if (vehicle != null) {
            order.setVehicleId(vehicle.getId());
        }
        order.setStatus("ACCEPTED");
        order.setAcceptTime(LocalDateTime.now());
        
        orderMapper.updateById(order);
        
        // 更新司机状态为营运中
        driver.setWorkStatus("BUSY");
        driverMapper.updateById(driver);
    }

    @Override
    public List<OrderVO> getAllPendingOrders() {
        List<Order> orders = orderMapper.selectByStatus("PENDING", null);
        
        return orders.stream()
                .map(order -> {
                    OrderVO vo = convertToVO(order);
                    // 获取乘客信息
                    if (order.getPassengerId() != null) {
                        SysUser passenger = sysUserMapper.selectById(order.getPassengerId());
                        if (passenger != null) {
                            vo.setPassengerName(passenger.getRealName());
                            vo.setPassengerPhone(passenger.getPhone());
                        }
                    }
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<DriverVO> getAvailableDrivers() {
        List<String> workStatusList = Arrays.asList("ONLINE");
        List<Driver> drivers = driverMapper.selectByAuditStatusAndWorkStatusIn("APPROVED", workStatusList);
        
        return drivers.stream()
                .map(driver -> {
                    DriverVO vo = new DriverVO();
                    BeanUtils.copyProperties(driver, vo);
                    
                    // 获取车辆信息
                    Vehicle vehicle = vehicleMapper.selectByDriverId(driver.getId());
                    if (vehicle != null) {
                        VehicleVO vehicleVO = new VehicleVO();
                        BeanUtils.copyProperties(vehicle, vehicleVO);
                        vo.setVehicle(vehicleVO);
                    }
                    
                    return vo;
                })
                .collect(Collectors.toList());
    }

    private OrderVO convertToVO(Order order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);
        vo.setStatusText(STATUS_MAP.get(order.getStatus()));
        
        // 获取司机信息
        if (order.getDriverId() != null) {
            Driver driver = driverMapper.selectById(order.getDriverId());
            if (driver != null) {
                vo.setDriverName(driver.getName());
                vo.setDriverPhone(driver.getPhone());
            }
        }
        
        // 获取车辆信息
        if (order.getVehicleId() != null) {
            Vehicle vehicle = vehicleMapper.selectById(order.getVehicleId());
            if (vehicle != null) {
                vo.setPlateNo(vehicle.getPlateNo());
            }
        }
        
        return vo;
    }

    /**
     * 计算两点间距离(公里)
     */
    private BigDecimal calculateDistance(double lng1, double lat1, double lng2, double lat2) {
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double a = radLat1 - radLat2;
        double b = Math.toRadians(lng1) - Math.toRadians(lng2);
        double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2) +
                Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)));
        s = s * 6371; // 地球半径
        return BigDecimal.valueOf(s).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 计算费用
     */
    private BigDecimal calculateFare(BigDecimal distance) {
        BigDecimal baseFare = getConfigValue("BASE_FARE", new BigDecimal("10"));
        BigDecimal baseDistance = getConfigValue("BASE_DISTANCE", new BigDecimal("3"));
        BigDecimal pricePerKm = getConfigValue("PRICE_PER_KM", new BigDecimal("2.5"));
        
        if (distance.compareTo(baseDistance) <= 0) {
            return baseFare;
        }
        
        BigDecimal extraDistance = distance.subtract(baseDistance);
        BigDecimal extraFare = extraDistance.multiply(pricePerKm);
        
        return baseFare.add(extraFare).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal getConfigValue(String key, BigDecimal defaultValue) {
        SystemConfig config = systemConfigMapper.selectByKey(key);
        if (config != null && config.getConfigValue() != null) {
            try {
                return new BigDecimal(config.getConfigValue());
            } catch (Exception e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }
}
