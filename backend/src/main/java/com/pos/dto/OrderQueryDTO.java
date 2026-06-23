package com.pos.dto;

import lombok.Data;

/**
 * 订单查询条件
 */
@Data
public class OrderQueryDTO {

    /** 订单号 */
    private String orderNo;

    /** 订阅者姓名（模糊查询） */
    private String subscriberName;

    /** 报刊/杂志名称（模糊查询） */
    private String publicationName;

    /** 出版社名称 */
    private String publisherName;

    /** 期刊号/ISSN */
    private String issnCn;

    /** 年份 */
    private Integer year;

    /** 订阅起始日期 */
    private String startDate;

    /** 订阅结束日期 */
    private String endDate;

    /** 订单状态 */
    private String status;

    /** 页码 */
    private Integer page = 1;

    /** 每页大小 */
    private Integer size = 10;
}
