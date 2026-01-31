package com.taxi.dto;

import lombok.Data;

/**
 * 司机查询DTO
 */
@Data
public class DriverQueryDTO {
    private String name;
    private String phone;
    private String auditStatus;
    private String workStatus;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
