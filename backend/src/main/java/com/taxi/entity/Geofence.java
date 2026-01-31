package com.taxi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 电子围栏实体
 */
@Data
@TableName("geofence")
public class Geofence implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 围栏名称 */
    private String name;

    /** 类型: AIRPORT-机场, STATION-火车站, HOSPITAL-医院, SCENIC-景区, OTHER-其他 */
    private String type;

    /** 围栏坐标点(JSON数组) */
    private String coordinates;

    /** 中心点经度 */
    private Double centerLng;

    /** 中心点纬度 */
    private Double centerLat;

    /** 半径(米) */
    private Integer radius;

    /** 优先级调度 */
    private Integer priority;

    /** 状态: 0-禁用, 1-启用 */
    private Integer status;

    /** 描述 */
    private String description;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
