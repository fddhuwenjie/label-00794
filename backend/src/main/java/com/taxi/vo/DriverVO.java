package com.taxi.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 司机信息VO
 */
@Data
public class DriverVO {
    private Long id;
    private Long userId;
    private String name;
    private String phone;
    private String idCard;
    private String licenseNo;
    private String auditStatus;
    private String auditRemark;
    private LocalDateTime auditTime;
    private String workStatus;
    private BigDecimal rating;
    private Integer totalOrders;
    private LocalDateTime createTime;
    
    /** 绑定的车辆信息 */
    private VehicleVO vehicle;
}
