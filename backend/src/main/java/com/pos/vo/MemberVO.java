package com.pos.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MemberVO {

    private Long subscriberId;

    private Long userId;

    private String subscriberName;

    private String phone;

    private Integer points;

    private String level;

    private String levelName;

    private Integer discount;

    private BigDecimal totalSpent;

    private BigDecimal availableDiscount;
}