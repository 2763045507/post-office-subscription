package com.pos.controller.internal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pos.common.PageResult;
import com.pos.common.Result;
import com.pos.entity.Payment;
import com.pos.entity.SubscriptionOrder;
import com.pos.service.DeliveryService;
import com.pos.service.PaymentService;
import com.pos.service.SubscriptionOrderService;
import com.pos.vo.DeliveryVO;
import com.pos.vo.OrderSummaryVO;
import com.pos.vo.OrderVO;
import com.pos.vo.PaymentSummaryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 内务管理子系统
 */
@RestController
@RequestMapping("/api/internal")
@RequiredArgsConstructor
public class InternalController {

    private final SubscriptionOrderService orderService;
    private final DeliveryService deliveryService;
    private final PaymentService paymentService;

    // ===== 订单管理 =====

    /**
     * 多条件查询订单
     * 支持按出版社、报社、期刊号、报刊名、杂志名、订单号、订阅者、订阅日期、年份查询
     */
    @GetMapping("/orders")
    public Result<PageResult<SubscriptionOrder>> queryOrders(
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String subscriberName,
            @RequestParam(required = false) String publicationName,
            @RequestParam(required = false) String publisherName,
            @RequestParam(required = false) String issnCn,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        Map<String, Object> params = new HashMap<>();
        params.put("orderNo", orderNo);
        params.put("subscriberName", subscriberName);
        params.put("publicationName", publicationName);
        params.put("publisherName", publisherName);
        params.put("issnCn", issnCn);
        params.put("year", year);
        params.put("startDate", startDate);
        params.put("endDate", endDate);

        IPage<SubscriptionOrder> result = orderService.queryOrders(params, page, size);
        return Result.ok(PageResult.of(result));
    }

    /**
     * 订单详情
     */
    @GetMapping("/orders/{id}")
    public Result<OrderVO> getOrderDetail(@PathVariable Long id) {
        OrderVO vo = orderService.getOrderDetail(id);
        return Result.ok(vo);
    }

    /**
     * 查询用户自己的订单
     */
    @GetMapping("/orders/my")
    public Result<PageResult<SubscriptionOrder>> getMyOrders(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        LambdaQueryWrapper<SubscriptionOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SubscriptionOrder::getUserId, userId)
                .orderByDesc(SubscriptionOrder::getCreatedAt);

        IPage<SubscriptionOrder> result = orderService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result));
    }

    /**
     * 按出版社汇总订单统计
     */
    @GetMapping("/orders/summary")
    public Result<List<OrderSummaryVO>> getOrderSummary() {
        List<OrderSummaryVO> summary = orderService.getOrderSummary();
        return Result.ok(summary);
    }

    /**
     * 按年份统计
     */
    @GetMapping("/orders/yearly-stats")
    public Result<List<Map<String, Object>>> getYearlyStats() {
        List<Map<String, Object>> stats = orderService.getYearlyStatistics();
        return Result.ok(stats);
    }

    // ===== 投递管理 =====

    /**
     * 按季度和地址查询投递列表
     */
    @GetMapping("/deliveries")
    public Result<PageResult<DeliveryVO>> queryDeliveries(
            @RequestParam(required = false) String quarter,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        Map<String, Object> params = new HashMap<>();
        params.put("quarter", quarter);
        params.put("address", address);
        params.put("status", status);

        IPage<DeliveryVO> result = deliveryService.queryDeliveries(params, page, size);
        return Result.ok(PageResult.of(result));
    }

    /**
     * 导出投递列表
     */
    @GetMapping("/deliveries/export")
    public Result<List<DeliveryVO>> exportDeliveries(
            @RequestParam(required = false) String quarter,
            @RequestParam(required = false) String address) {

        Map<String, Object> params = new HashMap<>();
        params.put("quarter", quarter);
        params.put("address", address);

        List<DeliveryVO> list = deliveryService.exportDeliveries(params);
        return Result.ok(list);
    }

    /**
     * 更新投递状态
     */
    @PutMapping("/deliveries/{id}/status")
    public Result<Void> updateDeliveryStatus(@PathVariable Long id, @RequestParam String status) {
        deliveryService.updateDeliveryStatus(id, status);
        return Result.ok();
    }

    // ===== 报费管理 =====

    /**
     * 收费记录查询
     */
    @GetMapping("/payments")
    public Result<PageResult<Payment>> queryPayments(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge(Payment::getPaymentDate, startDate + " 00:00:00");
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le(Payment::getPaymentDate, endDate + " 23:59:59");
        }
        wrapper.orderByDesc(Payment::getPaymentDate);

        IPage<Payment> result = paymentService.page(new Page<>(page, size), wrapper);
        return Result.ok(PageResult.of(result));
    }

    /**
     * 收费统计汇总
     */
    @GetMapping("/payments/summary")
    public Result<PaymentSummaryVO> getPaymentSummary(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        PaymentSummaryVO summary = paymentService.getPaymentSummary(startDate, endDate);
        return Result.ok(summary);
    }

    /**
     * 按月份收费统计
     */
    @GetMapping("/payments/monthly-stats")
    public Result<List<Map<String, Object>>> getMonthlyStats() {
        List<Map<String, Object>> stats = paymentService.getMonthlyStatistics();
        return Result.ok(stats);
    }
}
