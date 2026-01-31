package com.taxi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 */
@Data
@TableName("`order`")
public class Order implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单号 */
    private String orderNo;

    /** 乘客ID */
    private Long passengerId;

    /** 乘客姓名 */
    private String passengerName;

    /** 乘客电话 */
    private String passengerPhone;

    /** 司机ID */
    private Long driverId;

    /** 车辆ID */
    private Long vehicleId;

    /** 起点地址 */
    private String startAddress;

    /** 起点经度 */
    private BigDecimal startLng;

    /** 起点纬度 */
    private BigDecimal startLat;

    /** 终点地址 */
    private String endAddress;

    /** 终点经度 */
    private BigDecimal endLng;

    /** 终点纬度 */
    private BigDecimal endLat;

    /** 行政区域编码 */
    private String districtCode;

    /** 行政区域名称 */
    private String districtName;

    /** 预估距离(公里) */
    private BigDecimal estimatedDistance;

    /** 实际距离(公里) */
    private BigDecimal actualDistance;

    /** 预估费用 */
    private BigDecimal estimatedFare;

    /** 实际费用 */
    private BigDecimal actualFare;

    /** 订单状态: PENDING-待接单, ACCEPTED-已接单, ARRIVED-已到达, IN_PROGRESS-行程中, COMPLETED-已完成, CANCELLED-已取消 */
    private String status;

    /** 下单时间 */
    private LocalDateTime orderTime;

    /** 接单时间 */
    private LocalDateTime acceptTime;

    /** 到达上车点时间 */
    private LocalDateTime arriveTime;

    /** 开始行程时间 */
    private LocalDateTime startTime;

    /** 完成时间 */
    private LocalDateTime completeTime;

    /** 取消时间 */
    private LocalDateTime cancelTime;

    /** 取消原因 */
    private String cancelReason;

    /** 乘客评分 */
    private Integer passengerRating;

    /** 乘客评价 */
    private String passengerComment;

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
