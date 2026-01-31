package com.taxi.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 司机注册请求DTO
 */
@Data
public class DriverRegisterDTO {
    
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    @NotBlank(message = "密码不能为空")
    private String password;
    
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @NotBlank(message = "姓名不能为空")
    private String name;
    
    /** 身份证号 */
    private String idCard;
    
    /** 身份证照片正面 */
    private String idCardFront;
    
    /** 身份证照片背面 */
    private String idCardBack;
    
    /** 驾驶证号 */
    private String licenseNo;
    
    /** 驾驶证照片 */
    private String licenseImage;
    
    /** 从业资格证号 */
    private String qualificationNo;
    
    /** 从业资格证照片 */
    private String qualificationImage;
}
