package com.taxi.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 热力图点VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HeatmapPointVO {
    private Double lng;
    private Double lat;
    private Integer count;
}
