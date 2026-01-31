package com.taxi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 车辆实体
 */
@Data
@TableName("vehicle")
public class Vehicle implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 车牌号 */
    private String plateNo;

    /** 品牌 */
    private String brand;

    /** 型号 */
    private String model;

    /** 颜色 */
    private String color;

    /** 车辆类型 */
    private String vehicleType;

    /** 座位数 */
    private Integer seats;

    /** 绑定司机ID */
    private Long driverId;

    /** 车辆状态: AVAILABLE-可用, IN_USE-使用中, MAINTENANCE-维修中 */
    private String status;

    /** 行驶证照片 */
    private String licenseImage;

    /** 保险到期日 */
    private LocalDate insuranceExpiry;

    /** 年检到期日 */
    private LocalDate inspectionExpiry;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
