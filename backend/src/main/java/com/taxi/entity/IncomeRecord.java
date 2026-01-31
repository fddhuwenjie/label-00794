package com.taxi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 收入记录实体
 */
@Data
@TableName("income_record")
public class IncomeRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 司机ID */
    private Long driverId;

    /** 订单ID */
    private Long orderId;

    /** 金额 */
    private BigDecimal amount;

    /** 类型: ORDER-订单收入, BONUS-奖励, DEDUCTION-扣款 */
    private String type;

    /** 备注 */
    private String remark;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
