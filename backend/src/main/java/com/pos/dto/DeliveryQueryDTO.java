package com.pos.dto;

import lombok.Data;

/**
 * 投递查询条件
 */
@Data
public class DeliveryQueryDTO {

    /** 季度（如 2026Q1） */
    private String quarter;

    /** 投递地址（模糊查询） */
    private String address;

    /** 投递状态 */
    private String status;

    private Integer page = 1;

    private Integer size = 10;
}
