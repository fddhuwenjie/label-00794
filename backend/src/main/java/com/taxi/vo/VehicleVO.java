package com.taxi.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 车辆信息VO
 */
@Data
public class VehicleVO {
    private Long id;
    private String plateNo;
    private String brand;
    private String model;
    private String color;
    private String vehicleType;
    private Integer seats;
    private Long driverId;
    private String driverName;
    private String status;
    private LocalDate insuranceExpiry;
    private LocalDate inspectionExpiry;
    private LocalDateTime createTime;
}
