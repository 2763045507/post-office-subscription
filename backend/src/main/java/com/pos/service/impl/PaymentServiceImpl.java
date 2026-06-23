package com.pos.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pos.entity.Payment;
import com.pos.mapper.PaymentMapper;
import com.pos.service.PaymentService;
import com.pos.vo.PaymentSummaryVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class PaymentServiceImpl extends ServiceImpl<PaymentMapper, Payment> implements PaymentService {

    @Override
    public PaymentSummaryVO getPaymentSummary(String startDate, String endDate) {
        Map<String, Object> summary = baseMapper.selectPaymentSummary(startDate, endDate);

        PaymentSummaryVO vo = new PaymentSummaryVO();
        vo.setStartDate(startDate);
        vo.setEndDate(endDate);
        if (summary != null) {
            Object totalCountObj = summary.get("total_count");
            vo.setTotalCount(totalCountObj != null ? ((Number) totalCountObj).intValue() : 0);
            
            Object totalAmountObj = summary.get("total_amount");
            vo.setTotalAmount(totalAmountObj != null ? BigDecimal.valueOf(((Number) totalAmountObj).doubleValue()) : BigDecimal.ZERO);
            
            Object cashAmountObj = summary.get("cash_amount");
            vo.setCashAmount(cashAmountObj != null ? BigDecimal.valueOf(((Number) cashAmountObj).doubleValue()) : BigDecimal.ZERO);
            
            Object transferAmountObj = summary.get("transfer_amount");
            vo.setTransferAmount(transferAmountObj != null ? BigDecimal.valueOf(((Number) transferAmountObj).doubleValue()) : BigDecimal.ZERO);
            
            Object checkAmountObj = summary.get("check_amount");
            vo.setCheckAmount(checkAmountObj != null ? BigDecimal.valueOf(((Number) checkAmountObj).doubleValue()) : BigDecimal.ZERO);
        }
        return vo;
    }

    @Override
    public List<Map<String, Object>> getMonthlyStatistics() {
        return baseMapper.selectMonthlyStatistics();
    }

    @Override
    public Payment getByOrderId(Long orderId) {
        LambdaQueryWrapper<Payment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Payment::getOrderId, orderId);
        return getOne(wrapper);
    }
}
