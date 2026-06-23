package com.pos.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 收费统计汇总
 */
@Data
public class PaymentSummaryVO {

    /** 收费总笔数 */
    private Integer totalCount;

    /** 收费总金额 */
    private BigDecimal totalAmount;

    /** 现金收费金额 */
    private BigDecimal cashAmount;

    /** 转账收费金额 */
    private BigDecimal transferAmount;

    /** 支票收费金额 */
    private BigDecimal checkAmount;

    /** 统计开始日期 */
    private String startDate;

    /** 统计结束日期 */
    private String endDate;
}
