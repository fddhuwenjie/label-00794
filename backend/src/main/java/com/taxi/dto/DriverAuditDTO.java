package com.taxi.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 司机审核DTO
 */
@Data
public class DriverAuditDTO {
    
    @NotNull(message = "司机ID不能为空")
    private Long driverId;
    
    @NotBlank(message = "审核状态不能为空")
    private String auditStatus; // APPROVED, REJECTED
    
    private String auditRemark;
}
