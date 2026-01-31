package com.taxi.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import java.time.LocalDate;

/**
 * 车辆DTO
 */
@Data
public class VehicleDTO {
    
    private Long id;
    
    @NotBlank(message = "车牌号不能为空")
    private String plateNo;
    
    private String brand;
    private String model;
    private String color;
    private String vehicleType;
    private Integer seats;
    private Long driverId;
    private String status;
    private String licenseImage;
    private LocalDate insuranceExpiry;
    private LocalDate inspectionExpiry;
}
