package com.taxi.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 电子围栏VO
 */
@Data
public class GeofenceVO {
    private Long id;
    private String name;
    private String type;
    private String typeText;
    private String coordinates;
    private Double centerLng;
    private Double centerLat;
    private Integer radius;
    private Integer priority;
    private Integer status;
    private String description;
    private LocalDateTime createTime;
}
