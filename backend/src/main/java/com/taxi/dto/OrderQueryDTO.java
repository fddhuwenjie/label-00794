package com.taxi.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 订单查询DTO
 */
@Data
public class OrderQueryDTO {
    private String orderNo;
    private Long driverId;
    private Long passengerId;
    private String status;
    private String districtCode;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
