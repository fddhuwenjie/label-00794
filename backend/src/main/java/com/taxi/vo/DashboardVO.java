package com.taxi.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 仪表盘数据VO
 */
@Data
public class DashboardVO {
    /** 今日订单数 */
    private Long todayOrders;
    
    /** 今日营收 */
    private BigDecimal todayRevenue;
    
    /** 在线司机数 */
    private Long onlineDrivers;
    
    /** 待审核司机数 */
    private Long pendingDrivers;
    
    /** 本月订单数 */
    private Long monthOrders;
    
    /** 本月营收 */
    private BigDecimal monthRevenue;
    
    /** 总订单数 */
    private Long totalOrders;
    
    /** 总司机数 */
    private Long totalDrivers;
}
