package com.pos.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pos.dto.OrderCreateDTO;
import com.pos.entity.*;
import com.pos.mapper.SubscriptionOrderMapper;
import com.pos.service.*;
import com.pos.vo.OrderSummaryVO;
import com.pos.vo.OrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubscriptionOrderServiceImpl extends ServiceImpl<SubscriptionOrderMapper, SubscriptionOrder>
        implements SubscriptionOrderService {

    private final SubscriberService subscriberService;
    private final PublicationService publicationService;
    private final PublisherService publisherService;
    private final OrderItemService orderItemService;
    private final PaymentService paymentService;
    private final DeliveryService deliveryService;
    private final MemberPointsService memberPointsService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(OrderCreateDTO dto) {
        // 1. 校验订阅者
        Subscriber subscriber = subscriberService.getById(dto.getSubscriberId());
        if (subscriber == null) {
            throw new IllegalArgumentException("订阅者不存在");
        }

        // 2. 校验订阅周期（最短为一个季度 ≈ 90天）
        long days = ChronoUnit.DAYS.between(dto.getSubscriptionStart(), dto.getSubscriptionEnd());
        if (days < 90) {
            throw new IllegalArgumentException("订阅最短期为季度（90天），当前订阅周期仅" + days + "天");
        }

        // 3. 生成订单编号
        String orderNo = generateOrderNo();

        // 4. 计算金额并创建订单
        String deliveryAddress = dto.getDeliveryAddress() != null
                ? dto.getDeliveryAddress() : subscriber.getAddress();

        SubscriptionOrder order = new SubscriptionOrder();
        order.setOrderNo(orderNo);
        order.setSubscriberId(subscriber.getId());
        order.setUserId(dto.getUserId());
        order.setSubscriptionStart(dto.getSubscriptionStart());
        order.setSubscriptionEnd(dto.getSubscriptionEnd());
        order.setStatus("CONFIRMED"); // 订单一旦确认，不得取消
        order.setDeliveryAddress(deliveryAddress);
        order.setNotes(dto.getNotes());
        order.setTotalAmount(BigDecimal.ZERO);

        save(order);

        // 5. 创建订单明细
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderCreateDTO.OrderItemDTO itemDTO : dto.getItems()) {
            Publication pub = publicationService.getById(itemDTO.getPublicationId());
            if (pub == null || !"ACTIVE".equals(pub.getStatus())) {
                throw new IllegalArgumentException("报刊/杂志[" + itemDTO.getPublicationId() + "]不存在或已停用");
            }
            if (itemDTO.getQuantity() <= 0) {
                throw new IllegalArgumentException("订阅份数必须大于0");
            }

            // 按订阅周期计算总价
            int periods = calculatePeriods(pub.getPeriodType(), dto.getSubscriptionStart(), dto.getSubscriptionEnd());
            BigDecimal itemTotal = pub.getUnitPrice()
                    .multiply(BigDecimal.valueOf(itemDTO.getQuantity()))
                    .multiply(BigDecimal.valueOf(periods));

            OrderItem item = new OrderItem();
            item.setOrderId(order.getId());
            item.setPublicationId(pub.getId());
            item.setQuantity(itemDTO.getQuantity());
            item.setUnitPrice(pub.getUnitPrice());
            item.setSubtotal(itemTotal.setScale(2, RoundingMode.HALF_UP));

            orderItemService.save(item);
            orderItems.add(item);
            totalAmount = totalAmount.add(item.getSubtotal());

            // 6. 生成投递记录（按季度拆分）
            generateDeliveryRecords(item, pub, dto.getSubscriptionStart(), dto.getSubscriptionEnd(), deliveryAddress);
        }

        // 7. 更新订单总金额
        order.setTotalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP));
        updateById(order);

        // 8. 创建付款记录
        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setPaymentDate(LocalDateTime.now());
        paymentService.save(payment);

        // 9. 增加会员积分（每消费1元获得1积分）
        if (dto.getUserId() != null && order.getTotalAmount().compareTo(BigDecimal.ZERO) > 0) {
            int pointsEarned = order.getTotalAmount().intValue();
            ((com.pos.service.impl.MemberPointsServiceImpl)memberPointsService).earnPointsByUserId(
                    dto.getUserId(), pointsEarned,
                    "订阅订单消费奖励", order.getId());
        }

        // 10. 返回订单详情
        return getOrderDetail(order.getId());
    }

    @Override
    public IPage<SubscriptionOrder> queryOrders(Map<String, Object> params, int page, int size) {
        Page<SubscriptionOrder> pageParam = new Page<>(page, size);
        return baseMapper.selectOrderPage(pageParam, params);
    }

    @Override
    public OrderVO getOrderDetail(Long orderId) {
        SubscriptionOrder order = getById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }

        Subscriber subscriber = subscriberService.getById(order.getSubscriberId());

        OrderVO vo = new OrderVO();
        vo.setId(order.getId());
        vo.setOrderNo(order.getOrderNo());
        vo.setSubscriberId(order.getSubscriberId());
        vo.setSubscriberName(subscriber != null ? subscriber.getName() : "未知");
        vo.setSubscriberPhone(subscriber != null ? subscriber.getPhone() : "");
        vo.setTotalAmount(order.getTotalAmount());
        vo.setSubscriptionStart(order.getSubscriptionStart());
        vo.setSubscriptionEnd(order.getSubscriptionEnd());
        vo.setStatus(order.getStatus());
        vo.setDeliveryAddress(order.getDeliveryAddress());
        vo.setNotes(order.getNotes());
        vo.setCreatedAt(order.getCreatedAt());

        // 订单明细
        List<OrderItem> items = orderItemService.getByOrderId(order.getId());
        List<OrderVO.OrderItemVO> itemVOs = new ArrayList<>();
        for (OrderItem item : items) {
            Publication pub = publicationService.getById(item.getPublicationId());
            Publisher publisher = pub != null
                    ? publisherService.getById(pub.getPublisherId()) : null;

            OrderVO.OrderItemVO itemVO = new OrderVO.OrderItemVO();
            itemVO.setId(item.getId());
            itemVO.setPublicationId(item.getPublicationId());
            itemVO.setPublicationName(pub != null ? pub.getName() : "未知");
            itemVO.setPublicationType(pub != null ? pub.getType() : "");
            itemVO.setPeriodType(pub != null ? pub.getPeriodType() : "");
            itemVO.setPublisherName(publisher != null ? publisher.getName() : "未知");
            itemVO.setQuantity(item.getQuantity());
            itemVO.setUnitPrice(item.getUnitPrice());
            itemVO.setSubtotal(item.getSubtotal());
            itemVOs.add(itemVO);
        }
        vo.setItems(itemVOs);

        // 付款信息
        Payment payment = paymentService.getByOrderId(order.getId());
        if (payment != null) {
            OrderVO.PaymentVO paymentVO = new OrderVO.PaymentVO();
            paymentVO.setId(payment.getId());
            paymentVO.setAmount(payment.getAmount());
            paymentVO.setPaymentMethod(payment.getPaymentMethod());
            paymentVO.setPaymentDate(payment.getPaymentDate());
            vo.setPayment(paymentVO);
        }

        return vo;
    }

    @Override
    public List<OrderSummaryVO> getOrderSummary() {
        return baseMapper.selectOrderSummary();
    }

    @Override
    public List<OrderVO> getSubscriberOrders(Long subscriberId) {
        LambdaQueryWrapper<SubscriptionOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SubscriptionOrder::getSubscriberId, subscriberId)
                .orderByDesc(SubscriptionOrder::getCreatedAt);
        List<SubscriptionOrder> orders = list(wrapper);
        return orders.stream()
                .map(o -> getOrderDetail(o.getId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> getYearlyStatistics() {
        return baseMapper.selectYearlyStatistics();
    }

    // ===== 私有辅助方法 =====

    private String generateOrderNo() {
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = String.format("%05d", new Random().nextInt(100000));
        return "SUB-" + datePart + "-" + randomPart;
    }

    /**
     * 按发行周期计算订阅期间内的期数
     */
    private int calculatePeriods(String periodType, LocalDate start, LocalDate end) {
        long days = ChronoUnit.DAYS.between(start, end);
        switch (periodType) {
            case "DAILY":   return (int) days;           // 日报：每天一期
            case "WEEKLY":  return (int) (days / 7);      // 周刊：每周一期
            case "MONTHLY": return (int) (days / 30);     // 月刊：每月一期
            case "QUARTERLY":return (int) (days / 90);    // 季刊：每季度一期
            default:        return (int) (days / 30);     // 默认按月
        }
    }

    /**
     * 按季度生成投递记录
     */
    private void generateDeliveryRecords(OrderItem item, Publication pub,
                                          LocalDate start, LocalDate end, String address) {
        // 按季度分段
        LocalDate current = start;
        while (current.isBefore(end)) {
            int quarterMonth = ((current.getMonthValue() - 1) / 3) + 1;
            String quarter = current.getYear() + "Q" + quarterMonth;

            // 计算本季度内的天数
            LocalDate quarterEnd = current.plusMonths(3).withDayOfMonth(1);
            if (quarterEnd.isAfter(end)) {
                quarterEnd = end;
            }

            Delivery delivery = new Delivery();
            delivery.setOrderItemId(item.getId());
            delivery.setQuarter(quarter);
            delivery.setDeliveryAddress(address);
            delivery.setQuantity(item.getQuantity());
            delivery.setStatus("PENDING");
            deliveryService.save(delivery);

            current = quarterEnd;
        }
    }
}
