package com.taxi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 行政区域实体 (湛江市区域)
 */
@Data
@TableName("district")
public class District implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 区域名称 */
    private String name;

    /** 区域编码 */
    private String code;

    /** 父级ID */
    private Long parentId;

    /** 级别: 1-市, 2-区/县 */
    private Integer level;

    /** 中心经度 */
    private BigDecimal centerLng;

    /** 中心纬度 */
    private BigDecimal centerLat;

    /** 排序 */
    private Integer sort;
}
