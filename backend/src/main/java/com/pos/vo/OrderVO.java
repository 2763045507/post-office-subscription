package com.pos.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单视图对象
 */
@Data
public class OrderVO {

    private Long id;
    private String orderNo;
    private Long subscriberId;
    private String subscriberName;
    private String subscriberPhone;
    private BigDecimal totalAmount;
    private LocalDate subscriptionStart;
    private LocalDate subscriptionEnd;
    private String status;
    private String deliveryAddress;
    private String notes;
    private LocalDateTime createdAt;

    /** 订单明细 */
    private List<OrderItemVO> items;

    /** 付款信息 */
    private PaymentVO payment;

    @Data
    public static class OrderItemVO {
        private Long id;
        private Long publicationId;
        private String publicationName;
        private String publicationType;
        private String periodType;
        private String publisherName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
    }

    @Data
    public static class PaymentVO {
        private Long id;
        private BigDecimal amount;
        private String paymentMethod;
        private LocalDateTime paymentDate;
    }
}
