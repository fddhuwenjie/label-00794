package com.taxi.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单VO
 */
@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long passengerId;
    private String passengerName;
    private String passengerPhone;
    private Long driverId;
    private String driverName;
    private String driverPhone;
    private Long vehicleId;
    private String plateNo;
    private String startAddress;
    private BigDecimal startLng;
    private BigDecimal startLat;
    private String endAddress;
    private BigDecimal endLng;
    private BigDecimal endLat;
    private String districtCode;
    private String districtName;
    private BigDecimal estimatedDistance;
    private BigDecimal actualDistance;
    private BigDecimal estimatedFare;
    private BigDecimal actualFare;
    private String status;
    private String statusText;
    private LocalDateTime orderTime;
    private LocalDateTime acceptTime;
    private LocalDateTime arriveTime;
    private LocalDateTime startTime;
    private LocalDateTime completeTime;
    private LocalDateTime cancelTime;
    private String cancelReason;
    private Integer passengerRating;
    private String passengerComment;
    private LocalDateTime createTime;
    
    /** 智能派单推荐理由 */
    private String recommendReason;
}
