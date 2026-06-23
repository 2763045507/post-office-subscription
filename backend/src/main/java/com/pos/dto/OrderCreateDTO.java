package com.pos.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 创建订阅订单请求
 */
@Data
public class OrderCreateDTO {

    private Long userId;

    @NotNull(message = "订阅者ID不能为空")
    private Long subscriberId;

    @NotNull(message = "订阅起始日期不能为空")
    private LocalDate subscriptionStart;

    @NotNull(message = "订阅结束日期不能为空")
    private LocalDate subscriptionEnd;

    private String deliveryAddress;

    /** 付款方式: CASH / TRANSFER / CHECK */
    @NotNull(message = "付款方式不能为空")
    private String paymentMethod;

    private String notes;

    @NotEmpty(message = "订单明细不能为空")
    @Valid
    private List<OrderItemDTO> items;

    @Data
    public static class OrderItemDTO {
        @NotNull(message = "报刊杂志ID不能为空")
        private Long publicationId;

        @NotNull(message = "订阅份数不能为空")
        private Integer quantity;
    }
}
