package com.pos.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pos.entity.MemberPoints;
import com.pos.vo.MemberVO;

import java.math.BigDecimal;

public interface MemberPointsService extends IService<MemberPoints> {

    MemberPoints getBySubscriberId(Long subscriberId);

    MemberPoints createOrGet(Long subscriberId);

    void earnPoints(Long subscriberId, Integer amount, String description, Long orderId);

    boolean spendPoints(Long subscriberId, Integer amount, String description);

    void updateSpent(Long subscriberId, BigDecimal amount);

    MemberVO getMemberInfo(Long subscriberId);

    BigDecimal calculateDiscount(Long subscriberId, BigDecimal totalAmount);
}