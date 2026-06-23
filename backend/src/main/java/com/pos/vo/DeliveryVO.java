package com.pos.vo;

import lombok.Data;

/**
 * 投递视图对象
 */
@Data
public class DeliveryVO {

    private Long id;
    private Long orderItemId;
    private Long orderId;
    private String orderNo;
    private String quarter;
    private String deliveryAddress;
    private String subscriberName;
    private String publicationName;
    private String periodType;
    private Integer quantity;
    private String status;
}
