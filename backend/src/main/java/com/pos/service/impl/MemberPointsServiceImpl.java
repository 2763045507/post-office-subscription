package com.pos.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pos.entity.MemberPoints;
import com.pos.entity.PointsRecord;
import com.pos.entity.Subscriber;
import com.pos.mapper.MemberPointsMapper;
import com.pos.mapper.PointsRecordMapper;
import com.pos.mapper.SubscriberMapper;
import com.pos.service.MemberPointsService;
import com.pos.vo.MemberVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class MemberPointsServiceImpl extends ServiceImpl<MemberPointsMapper, MemberPoints> implements MemberPointsService {

    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    @Autowired
    private SubscriberMapper subscriberMapper;

    @Override
    public MemberPoints getBySubscriberId(Long subscriberId) {
        return baseMapper.selectOne(new LambdaQueryWrapper<MemberPoints>()
                .eq(MemberPoints::getSubscriberId, subscriberId));
    }

    public MemberPoints getByUserId(Long userId) {
        return baseMapper.selectOne(new LambdaQueryWrapper<MemberPoints>()
                .eq(MemberPoints::getUserId, userId));
    }

    @Override
    public MemberPoints createOrGet(Long subscriberId) {
        MemberPoints memberPoints = getBySubscriberId(subscriberId);
        if (memberPoints == null) {
            memberPoints = new MemberPoints();
            memberPoints.setSubscriberId(subscriberId);
            memberPoints.setPoints(0);
            memberPoints.setLevel(MemberPoints.LEVEL_NORMAL);
            memberPoints.setTotalSpent(BigDecimal.ZERO);
            baseMapper.insert(memberPoints);
        }
        return memberPoints;
    }

    public MemberPoints createOrGetByUserId(Long userId) {
        MemberPoints memberPoints = getByUserId(userId);
        if (memberPoints == null) {
            memberPoints = new MemberPoints();
            memberPoints.setUserId(userId);
            memberPoints.setPoints(0);
            memberPoints.setLevel(MemberPoints.LEVEL_NORMAL);
            memberPoints.setTotalSpent(BigDecimal.ZERO);
            baseMapper.insert(memberPoints);
        }
        return memberPoints;
    }

    @Override
    @Transactional
    public void earnPoints(Long subscriberId, Integer amount, String description, Long orderId) {
        MemberPoints memberPoints = createOrGet(subscriberId);
        baseMapper.addPoints(subscriberId, amount);

        PointsRecord record = new PointsRecord();
        record.setSubscriberId(subscriberId);
        record.setType(PointsRecord.TYPE_EARN);
        record.setAmount(amount);
        record.setDescription(description);
        record.setOrderId(orderId);
        pointsRecordMapper.insert(record);
    }

    @Transactional
    public void earnPointsByUserId(Long userId, Integer amount, String description, Long orderId) {
        MemberPoints memberPoints = createOrGetByUserId(userId);
        baseMapper.addPointsByUserId(userId, amount);

        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setType(PointsRecord.TYPE_EARN);
        record.setAmount(amount);
        record.setDescription(description);
        record.setOrderId(orderId);
        pointsRecordMapper.insert(record);
    }

    @Override
    @Transactional
    public boolean spendPoints(Long subscriberId, Integer amount, String description) {
        MemberPoints memberPoints = getBySubscriberId(subscriberId);
        if (memberPoints == null || memberPoints.getPoints() < amount) {
            return false;
        }
        int result = baseMapper.deductPoints(subscriberId, amount);
        if (result > 0) {
            PointsRecord record = new PointsRecord();
            record.setSubscriberId(subscriberId);
            record.setType(PointsRecord.TYPE_SPEND);
            record.setAmount(amount);
            record.setDescription(description);
            pointsRecordMapper.insert(record);
            return true;
        }
        return false;
    }

    @Transactional
    public boolean spendPointsByUserId(Long userId, Integer amount, String description) {
        MemberPoints memberPoints = getByUserId(userId);
        if (memberPoints == null || memberPoints.getPoints() < amount) {
            return false;
        }
        int result = baseMapper.deductPointsByUserId(userId, amount);
        if (result > 0) {
            PointsRecord record = new PointsRecord();
            record.setUserId(userId);
            record.setType(PointsRecord.TYPE_SPEND);
            record.setAmount(amount);
            record.setDescription(description);
            pointsRecordMapper.insert(record);
            return true;
        }
        return false;
    }

    @Override
    @Transactional
    public void updateSpent(Long subscriberId, BigDecimal amount) {
        MemberPoints memberPoints = createOrGet(subscriberId);
        BigDecimal newTotalSpent = memberPoints.getTotalSpent().add(amount);
        String newLevel = MemberPoints.calculateLevel(newTotalSpent);
        baseMapper.updateTotalSpent(subscriberId, amount, newLevel);
    }

    @Transactional
    public void updateSpentByUserId(Long userId, BigDecimal amount) {
        MemberPoints memberPoints = createOrGetByUserId(userId);
        BigDecimal newTotalSpent = memberPoints.getTotalSpent().add(amount);
        String newLevel = MemberPoints.calculateLevel(newTotalSpent);
        baseMapper.updateTotalSpentByUserId(userId, amount, newLevel);
    }

    @Override
    public MemberVO getMemberInfo(Long subscriberId) {
        MemberPoints memberPoints = createOrGet(subscriberId);
        Subscriber subscriber = subscriberMapper.selectById(subscriberId);

        MemberVO vo = new MemberVO();
        vo.setSubscriberId(subscriberId);
        vo.setSubscriberName(subscriber != null ? subscriber.getName() : "");
        vo.setPhone(subscriber != null ? subscriber.getPhone() : "");
        vo.setPoints(memberPoints.getPoints());
        vo.setLevel(memberPoints.getLevel());
        vo.setLevelName(memberPoints.getLevelName());
        vo.setDiscount(memberPoints.getDiscount());
        vo.setTotalSpent(memberPoints.getTotalSpent());
        vo.setAvailableDiscount(memberPoints.getTotalSpent().multiply(BigDecimal.valueOf(memberPoints.getDiscount() / 100.0)));

        return vo;
    }

    public MemberVO getMemberInfoByUserId(Long userId) {
        MemberPoints memberPoints = createOrGetByUserId(userId);

        MemberVO vo = new MemberVO();
        vo.setUserId(userId);
        vo.setPoints(memberPoints.getPoints());
        vo.setLevel(memberPoints.getLevel());
        vo.setLevelName(memberPoints.getLevelName());
        vo.setDiscount(memberPoints.getDiscount());
        vo.setTotalSpent(memberPoints.getTotalSpent());
        vo.setAvailableDiscount(memberPoints.getTotalSpent().multiply(BigDecimal.valueOf(memberPoints.getDiscount() / 100.0)));

        return vo;
    }

    @Override
    public BigDecimal calculateDiscount(Long subscriberId, BigDecimal totalAmount) {
        MemberPoints memberPoints = createOrGet(subscriberId);
        int discount = memberPoints.getDiscount();
        if (discount == 0) {
            return BigDecimal.ZERO;
        }
        return totalAmount.multiply(BigDecimal.valueOf(discount / 100.0));
    }
}