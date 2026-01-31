package com.taxi.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 订单创建DTO
 */
@Data
public class OrderCreateDTO {
    
    /** 乘客姓名 */
    private String passengerName;
    
    /** 乘客电话 */
    @NotBlank(message = "乘客电话不能为空")
    private String passengerPhone;
    
    /** 起点地址 */
    @NotBlank(message = "起点地址不能为空")
    private String startAddress;
    
    /** 起点经度 */
    @NotNull(message = "起点经度不能为空")
    private BigDecimal startLng;
    
    /** 起点纬度 */
    @NotNull(message = "起点纬度不能为空")
    private BigDecimal startLat;
    
    /** 终点地址 */
    @NotBlank(message = "终点地址不能为空")
    private String endAddress;
    
    /** 终点经度 */
    @NotNull(message = "终点经度不能为空")
    private BigDecimal endLng;
    
    /** 终点纬度 */
    @NotNull(message = "终点纬度不能为空")
    private BigDecimal endLat;
    
    /** 行政区域编码 */
    private String districtCode;
    
    /** 行政区域名称 */
    private String districtName;
}
