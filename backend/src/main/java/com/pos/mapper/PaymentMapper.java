package com.pos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pos.entity.Payment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface PaymentMapper extends BaseMapper<Payment> {

    /**
     * 收费统计汇总
     */
    @Select("SELECT " +
            "COUNT(*) AS total_count, " +
            "COALESCE(SUM(amount), 0) AS total_amount, " +
            "COALESCE(SUM(CASE WHEN payment_method = 'CASH' THEN amount ELSE 0 END), 0) AS cash_amount, " +
            "COALESCE(SUM(CASE WHEN payment_method = 'TRANSFER' THEN amount ELSE 0 END), 0) AS transfer_amount, " +
            "COALESCE(SUM(CASE WHEN payment_method = 'CHECK' THEN amount ELSE 0 END), 0) AS check_amount " +
            "FROM payment " +
            "WHERE payment_date BETWEEN #{startDate} AND #{endDate}")
    Map<String, Object> selectPaymentSummary(@Param("startDate") String startDate, @Param("endDate") String endDate);

    /**
     * 按月份统计收费
     */
    @Select("SELECT DATE_FORMAT(payment_date, '%Y-%m') AS month, " +
            "COUNT(*) AS count, " +
            "COALESCE(SUM(amount), 0) AS amount " +
            "FROM payment " +
            "GROUP BY DATE_FORMAT(payment_date, '%Y-%m') " +
            "ORDER BY month DESC")
    List<Map<String, Object>> selectMonthlyStatistics();
}
