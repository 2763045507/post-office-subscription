package com.pos.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pos.dto.OrderCreateDTO;
import com.pos.entity.SubscriptionOrder;
import com.pos.vo.OrderSummaryVO;
import com.pos.vo.OrderVO;

import java.util.List;
import java.util.Map;

public interface SubscriptionOrderService extends IService<SubscriptionOrder> {

    /**
     * 创建订阅订单（事务：订单+明细+付款+投递记录）
     */
    OrderVO createOrder(OrderCreateDTO dto);

    /**
     * 多条件查询订单
     */
    IPage<SubscriptionOrder> queryOrders(Map<String, Object> params, int page, int size);

    /**
     * 获取订单详情
     */
    OrderVO getOrderDetail(Long orderId);

    /**
     * 按出版社汇总订单统计
     */
    List<OrderSummaryVO> getOrderSummary();

    /**
     * 查询订阅者的订阅记录
     */
    List<OrderVO> getSubscriberOrders(Long subscriberId);

    /**
     * 按年份统计
     */
    List<Map<String, Object>> getYearlyStatistics();
}
