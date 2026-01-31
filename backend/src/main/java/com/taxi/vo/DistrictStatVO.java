package com.taxi.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 区域统计VO
 */
@Data
public class DistrictStatVO {
    private String districtCode;
    private String districtName;
    private Long orderCount;
    private BigDecimal totalFare;
    private BigDecimal avgFare;
}
