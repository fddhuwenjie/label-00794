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

import com.taxi.entity.DriverLocation;
import com.taxi.service.AMapTrafficService;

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
    @Autowired
    private DriverLocationMapper driverLocationMapper;
    @Autowired
    private AMapTrafficService aMapTrafficService;
    
    // 湛江热门区域（火车站、机场等）- 用于智能派单优先级计算
    private static final List<HotspotArea> HOTSPOT_AREAS = Arrays.asList(
        new HotspotArea("湛江站", 110.3594, 21.2707, 1.5, 1.5),      // 火车站，1.5km范围，权重1.5
        new HotspotArea("湛江西站", 110.2861, 21.2634, 1.5, 1.5),    // 高铁站
        new HotspotArea("湛江机场", 110.3583, 21.2147, 2.0, 1.8),    // 机场，2km范围，权重1.8
        new HotspotArea("霞山汽车站", 110.3983, 21.1918, 1.0, 1.3),  // 汽车站
        new HotspotArea("赤坎汽车站", 110.3594, 21.2707, 1.0, 1.3),  // 汽车站
        new HotspotArea("湛江港", 110.4056, 21.1918, 1.5, 1.4)       // 港口
    );
    
    // 热门区域内部类
    private static class HotspotArea {
        String name;
        double lng;
        double lat;
        double radiusKm;
        double weight;
        
        HotspotArea(String name, double lng, double lat, double radiusKm, double weight) {
            this.name = name;
            this.lng = lng;
            this.lat = lat;
            this.radiusKm = radiusKm;
            this.weight = weight;
        }
    }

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
        // 智能派单推荐：基于司机位置、订单距离、热门区域综合计算
        List<Order> pendingOrders = orderMapper.selectByStatus("PENDING", 50);
        
        if (pendingOrders.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 获取司机当前位置
        DriverLocation driverLocation = driverLocationMapper.selectByDriverId(driverId);
        double driverLng = driverLocation != null ? driverLocation.getLng().doubleValue() : 110.3594;
        double driverLat = driverLocation != null ? driverLocation.getLat().doubleValue() : 21.2707;
        
        // 计算每个订单的推荐分数并排序
        List<OrderWithScore> scoredOrders = pendingOrders.stream()
            .map(order -> {
                double score = calculateRecommendScore(order, driverLng, driverLat);
                return new OrderWithScore(order, score);
            })
            .sorted((a, b) -> Double.compare(b.score, a.score)) // 分数高的排前面
            .limit(10)
            .collect(Collectors.toList());
        
        return scoredOrders.stream()
                .map(os -> {
                    OrderVO vo = convertToVO(os.order);
                    // 添加推荐理由
                    vo.setRecommendReason(generateRecommendReason(os.order, driverLng, driverLat));
                    return vo;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * 计算订单推荐分数
     * 综合考虑：距离（越近分数越高）、热门区域（火车站/机场订单加权）、订单金额、实时路况
     */
    private double calculateRecommendScore(Order order, double driverLng, double driverLat) {
        double score = 100.0;
        
        // 1. 距离因素：司机到订单起点的距离（距离越近分数越高）
        double distanceToOrder = calculateDistance(
            driverLng, driverLat,
            order.getStartLng().doubleValue(), order.getStartLat().doubleValue()
        ).doubleValue();
        
        // 距离惩罚：每公里扣5分，最多扣50分
        double distancePenalty = Math.min(distanceToOrder * 5, 50);
        score -= distancePenalty;
        
        // 2. 热门区域加权：订单起点在热门区域（火车站、机场等）加分
        double hotspotBonus = calculateHotspotBonus(
            order.getStartLng().doubleValue(), 
            order.getStartLat().doubleValue()
        );
        score += hotspotBonus;
        
        // 3. 订单金额因素：预估费用越高分数越高（每10元加2分，最多加20分）
        if (order.getEstimatedFare() != null) {
            double fareBonus = Math.min(order.getEstimatedFare().doubleValue() / 10 * 2, 20);
            score += fareBonus;
        }
        
        // 4. 等待时间因素：等待时间越长优先级越高（每分钟加1分，最多加15分）
        if (order.getOrderTime() != null) {
            long waitMinutes = java.time.Duration.between(order.getOrderTime(), LocalDateTime.now()).toMinutes();
            double waitBonus = Math.min(waitMinutes, 15);
            score += waitBonus;
        }
        
        // 5. 实时路况因素：路况拥堵时降低优先级（需要配置高德API Key启用）
        // 拥堵系数越高，说明前往该订单的路况越差，应降低优先级
        double congestionFactor = aMapTrafficService.getRouteCongestionFactor(
            driverLng, driverLat,
            order.getStartLng().doubleValue(), order.getStartLat().doubleValue()
        );
        // 拥堵惩罚：(拥堵系数-1) * 10，最多扣20分
        // 畅通(1.0)不扣分，缓行(1.5)扣5分，拥堵(2.0)扣10分，严重拥堵(3.0)扣20分
        double congestionPenalty = Math.min((congestionFactor - 1.0) * 10, 20);
        score -= congestionPenalty;
        
        return score;
    }
    
    /**
     * 计算热门区域加分
     */
    private double calculateHotspotBonus(double lng, double lat) {
        for (HotspotArea hotspot : HOTSPOT_AREAS) {
            double distance = calculateDistance(lng, lat, hotspot.lng, hotspot.lat).doubleValue();
            if (distance <= hotspot.radiusKm) {
                // 在热门区域范围内，根据权重加分（基础20分 * 权重）
                return 20 * hotspot.weight;
            }
        }
        return 0;
    }
    
    /**
     * 生成推荐理由
     */
    private String generateRecommendReason(Order order, double driverLng, double driverLat) {
        List<String> reasons = new ArrayList<>();
        
        // 距离
        double distance = calculateDistance(
            driverLng, driverLat,
            order.getStartLng().doubleValue(), order.getStartLat().doubleValue()
        ).doubleValue();
        
        if (distance <= 1.0) {
            reasons.add("距您很近");
        } else if (distance <= 3.0) {
            reasons.add("距您" + String.format("%.1f", distance) + "km");
        }
        
        // 热门区域
        for (HotspotArea hotspot : HOTSPOT_AREAS) {
            double hotspotDist = calculateDistance(
                order.getStartLng().doubleValue(), 
                order.getStartLat().doubleValue(), 
                hotspot.lng, hotspot.lat
            ).doubleValue();
            if (hotspotDist <= hotspot.radiusKm) {
                reasons.add(hotspot.name + "附近");
                break;
            }
        }
        
        // 订单金额
        if (order.getEstimatedFare() != null && order.getEstimatedFare().doubleValue() >= 30) {
            reasons.add("预估¥" + order.getEstimatedFare().setScale(0, RoundingMode.HALF_UP));
        }
        
        // 实时路况（如果启用）
        if (aMapTrafficService.isTrafficEnabled()) {
            double congestionFactor = aMapTrafficService.getRouteCongestionFactor(
                driverLng, driverLat,
                order.getStartLng().doubleValue(), order.getStartLat().doubleValue()
            );
            if (congestionFactor <= 1.0) {
                reasons.add("路况畅通");
            } else if (congestionFactor <= 1.5) {
                reasons.add("路况缓行");
            }
            // 拥堵和严重拥堵不显示，避免负面信息
        }
        
        return reasons.isEmpty() ? "推荐接单" : String.join("·", reasons);
    }
    
    // 订单评分内部类
    private static class OrderWithScore {
        Order order;
        double score;
        
        OrderWithScore(Order order, double score) {
            this.order = order;
            this.score = score;
        }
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
