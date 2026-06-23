package com.pos.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.pos.entity.SubscriptionOrder;
import com.pos.vo.OrderSummaryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface SubscriptionOrderMapper extends BaseMapper<SubscriptionOrder> {

    /**
     * 多条件订单查询（支持按出版社/报刊名/杂志名/期刊号/订单号/订阅者/订阅日期/年份查询）
     */
    IPage<SubscriptionOrder> selectOrderPage(IPage<SubscriptionOrder> page, @Param("params") Map<String, Object> params);

    /**
     * 按出版社汇总订单统计
     */
    @Select("SELECT p.id AS publisher_id, p.name AS publisher_name, p.type AS publisher_type, " +
            "COUNT(DISTINCT so.id) AS order_count, " +
            "COALESCE(SUM(oi.quantity), 0) AS total_quantity, " +
            "COALESCE(SUM(oi.subtotal), 0) AS total_amount, " +
            "COUNT(DISTINCT pub.id) AS publication_count " +
            "FROM publisher p " +
            "LEFT JOIN publication pub ON pub.publisher_id = p.id " +
            "LEFT JOIN order_item oi ON oi.publication_id = pub.id " +
            "LEFT JOIN subscription_order so ON so.id = oi.order_id AND so.status = 'CONFIRMED' " +
            "GROUP BY p.id, p.name, p.type " +
            "ORDER BY total_amount DESC")
    List<OrderSummaryVO> selectOrderSummary();

    /**
     * 按年份统计订单数量
     */
    @Select("SELECT YEAR(so.subscription_start) AS year, " +
            "COUNT(DISTINCT so.id) AS order_count, " +
            "COALESCE(SUM(so.total_amount), 0) AS total_amount " +
            "FROM subscription_order so " +
            "WHERE so.status = 'CONFIRMED' " +
            "GROUP BY YEAR(so.subscription_start) " +
            "ORDER BY year DESC")
    List<Map<String, Object>> selectYearlyStatistics();
}
