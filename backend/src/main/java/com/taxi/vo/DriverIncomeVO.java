package com.taxi.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 司机收入统计VO
 */
@Data
public class DriverIncomeVO {
    /** 今日收入 */
    private BigDecimal todayIncome;
    
    /** 今日订单数 */
    private Integer todayOrders;
    
    /** 本周收入 */
    private BigDecimal weekIncome;
    
    /** 本周订单数 */
    private Integer weekOrders;
    
    /** 本月收入 */
    private BigDecimal monthIncome;
    
    /** 本月订单数 */
    private Integer monthOrders;
    
    /** 每日收入明细 */
    private List<DailyIncomeVO> dailyIncomes;
    
    @Data
    public static class DailyIncomeVO {
        private String date;
        private BigDecimal income;
        private Integer orders;
    }
}
