package com.taxi.dto;

import lombok.Data;

/**
 * 车辆查询DTO
 */
@Data
public class VehicleQueryDTO {
    private String plateNo;
    private String brand;
    private String status;
    private Long driverId;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
