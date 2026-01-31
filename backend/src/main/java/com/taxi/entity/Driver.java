package com.taxi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 司机实体
 */
@Data
@TableName("driver")
public class Driver implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联用户ID */
    private Long userId;

    /** 司机姓名 */
    private String name;

    /** 手机号 */
    private String phone;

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

    /** 审核状态: PENDING-待审核, APPROVED-已通过, REJECTED-已拒绝 */
    private String auditStatus;

    /** 审核备注 */
    private String auditRemark;

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 工作状态: OFFLINE-离线, ONLINE-在线空闲, BUSY-营运中 */
    private String workStatus;

    /** 评分 */
    private BigDecimal rating;

    /** 总订单数 */
    private Integer totalOrders;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
