package com.pos.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("subscription_order")
public class SubscriptionOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long subscriberId;
    private Long userId;
    private BigDecimal totalAmount;
    private LocalDate subscriptionStart;
    private LocalDate subscriptionEnd;
    /** CONFIRMED - 订单一旦确认不得取消 */
    private String status;
    private String deliveryAddress;
    private String notes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
