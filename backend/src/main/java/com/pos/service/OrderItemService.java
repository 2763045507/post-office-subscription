package com.pos.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pos.entity.OrderItem;

import java.util.List;

public interface OrderItemService extends IService<OrderItem> {

    /**
     * 根据订单ID查询明细
     */
    List<OrderItem> getByOrderId(Long orderId);
}
