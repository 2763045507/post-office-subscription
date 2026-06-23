package com.pos.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pos.entity.Payment;
import com.pos.vo.PaymentSummaryVO;

import java.util.List;
import java.util.Map;

public interface PaymentService extends IService<Payment> {

    /**
     * 收费统计汇总
     */
    PaymentSummaryVO getPaymentSummary(String startDate, String endDate);

    /**
     * 按月份统计收费
     */
    List<Map<String, Object>> getMonthlyStatistics();

    /**
     * 根据订单ID查询付款记录
     */
    Payment getByOrderId(Long orderId);
}
