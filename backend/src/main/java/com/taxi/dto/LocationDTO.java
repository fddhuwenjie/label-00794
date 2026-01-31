package com.taxi.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 位置上报DTO
 */
@Data
public class LocationDTO {
    
    @NotNull(message = "司机ID不能为空")
    private Long driverId;
    
    @NotNull(message = "经度不能为空")
    private BigDecimal lng;
    
    @NotNull(message = "纬度不能为空")
    private BigDecimal lat;
    
    /** 速度(km/h) */
    private BigDecimal speed;
    
    /** 方向角度 */
    private BigDecimal direction;
    
    /** 订单ID(行程中) */
    private Long orderId;
}
