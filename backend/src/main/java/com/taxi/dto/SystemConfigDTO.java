package com.taxi.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;

/**
 * 系统配置DTO
 */
@Data
public class SystemConfigDTO {
    
    private Long id;
    
    @NotBlank(message = "配置键不能为空")
    private String configKey;
    
    private String configValue;
    
    private String description;
    
    private String configType;
}
