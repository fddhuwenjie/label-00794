package com.taxi.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 司机位置VO
 */
@Data
public class DriverLocationVO {
    private Long id;
    private Long driverId;
    private String driverName;
    private String driverPhone;
    private String workStatus;
    private BigDecimal lng;
    private BigDecimal lat;
    private BigDecimal speed;
    private BigDecimal direction;
    private LocalDateTime updateTime;
    
    /** 绑定的车牌号 */
    private String plateNo;
}
