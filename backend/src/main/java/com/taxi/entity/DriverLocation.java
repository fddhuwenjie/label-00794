package com.taxi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 司机位置实体
 */
@Data
@TableName("driver_location")
public class DriverLocation implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 司机ID */
    private Long driverId;

    /** 经度 */
    private BigDecimal lng;

    /** 纬度 */
    private BigDecimal lat;

    /** 速度(km/h) */
    private BigDecimal speed;

    /** 方向角度 */
    private BigDecimal direction;

    /** 更新时间 */
    private LocalDateTime updateTime;
}
