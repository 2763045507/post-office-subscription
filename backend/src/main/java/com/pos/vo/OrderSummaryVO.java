package com.pos.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 按出版社汇总的订单统计
 */
@Data
public class OrderSummaryVO {

    /** 出版社ID */
    private Long publisherId;

    /** 出版社名称 */
    private String publisherName;

    /** 出版社类型 NEWSPAPER/MAGAZINE */
    private String publisherType;

    /** 订单总数 */
    private Integer orderCount;

    /** 订阅总份数 */
    private Integer totalQuantity;

    /** 总金额 */
    private BigDecimal totalAmount;

    /** 报刊/杂志种类数 */
    private Integer publicationCount;
}
