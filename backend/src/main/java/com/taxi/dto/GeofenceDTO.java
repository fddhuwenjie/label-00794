package com.taxi.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 电子围栏DTO
 */
@Data
public class GeofenceDTO {
    
    private Long id;
    
    @NotBlank(message = "围栏名称不能为空")
    private String name;
    
    @NotBlank(message = "围栏类型不能为空")
    private String type;
    
    private String coordinates;
    
    private Double centerLng;
    
    private Double centerLat;
    
    private Integer radius;
    
    private Integer priority;
    
    private Integer status;
    
    private String description;
}
