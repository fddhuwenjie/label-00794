package com.taxi.vo;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 热力图点VO
 */
@Data
@NoArgsConstructor
public class HeatmapPointVO {
    private Double lng;
    private Double lat;
    private Integer count;
    private String areaName;

    public HeatmapPointVO(Double lng, Double lat, Integer count) {
        this.lng = lng;
        this.lat = lat;
        this.count = count;
    }
}
