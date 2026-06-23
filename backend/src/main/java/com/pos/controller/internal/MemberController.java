package com.pos.controller.internal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pos.common.PageResult;
import com.pos.common.Result;
import com.pos.entity.MemberPoints;
import com.pos.entity.PointsRecord;
import com.pos.mapper.PointsRecordMapper;
import com.pos.service.MemberPointsService;
import com.pos.vo.MemberVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/internal/member")
public class MemberController {

    @Autowired
    private MemberPointsService memberPointsService;

    @Autowired
    private PointsRecordMapper pointsRecordMapper;

    @GetMapping("/info/{subscriberId}")
    public Result<MemberVO> getMemberInfo(@PathVariable Long subscriberId) {
        MemberVO memberInfo = memberPointsService.getMemberInfo(subscriberId);
        return Result.ok(memberInfo);
    }

    @GetMapping("/info/by-user/{userId}")
    public Result<MemberVO> getMemberInfoByUserId(@PathVariable Long userId) {
        MemberVO memberInfo = ((com.pos.service.impl.MemberPointsServiceImpl)memberPointsService).getMemberInfoByUserId(userId);
        return Result.ok(memberInfo);
    }

    @GetMapping("/points/{subscriberId}")
    public Result<MemberPoints> getMemberPoints(@PathVariable Long subscriberId) {
        MemberPoints memberPoints = memberPointsService.createOrGet(subscriberId);
        return Result.ok(memberPoints);
    }

    @GetMapping("/points/by-user/{userId}")
    public Result<MemberPoints> getMemberPointsByUserId(@PathVariable Long userId) {
        MemberPoints memberPoints = ((com.pos.service.impl.MemberPointsServiceImpl)memberPointsService).createOrGetByUserId(userId);
        return Result.ok(memberPoints);
    }

    @GetMapping("/points/history")
    public Result<PageResult<PointsRecord>> getPointsHistory(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long subscriberId,
            @RequestParam(required = false) Long userId) {
        Page<PointsRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PointsRecord> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(PointsRecord::getUserId, userId);
        } else if (subscriberId != null) {
            wrapper.eq(PointsRecord::getSubscriberId, subscriberId);
        }
        wrapper.orderByDesc(PointsRecord::getCreatedAt);

        IPage<PointsRecord> result = pointsRecordMapper.selectPage(page, wrapper);
        return Result.ok(PageResult.of(result.getRecords(), result.getTotal(), pageNum, pageSize));
    }

    @PostMapping("/points/earn")
    public Result<String> earnPoints(@RequestBody Map<String, Object> params) {
        Long subscriberId = params.get("subscriberId") != null ? Long.valueOf(params.get("subscriberId").toString()) : null;
        Long userId = params.get("userId") != null ? Long.valueOf(params.get("userId").toString()) : null;
        Integer amount = Integer.valueOf(params.get("amount").toString());
        String description = params.get("description") != null ? params.get("description").toString() : "";
        Long orderId = params.get("orderId") != null ? Long.valueOf(params.get("orderId").toString()) : null;

        if (userId != null) {
            ((com.pos.service.impl.MemberPointsServiceImpl)memberPointsService).earnPointsByUserId(userId, amount, description, orderId);
        } else if (subscriberId != null) {
            memberPointsService.earnPoints(subscriberId, amount, description, orderId);
        }
        return Result.ok("积分增加成功");
    }

    @PostMapping("/points/spend")
    public Result<String> spendPoints(@RequestBody Map<String, Object> params) {
        Long subscriberId = params.get("subscriberId") != null ? Long.valueOf(params.get("subscriberId").toString()) : null;
        Long userId = params.get("userId") != null ? Long.valueOf(params.get("userId").toString()) : null;
        Integer amount = Integer.valueOf(params.get("amount").toString());
        String description = params.get("description") != null ? params.get("description").toString() : "";

        boolean success;
        if (userId != null) {
            success = ((com.pos.service.impl.MemberPointsServiceImpl)memberPointsService).spendPointsByUserId(userId, amount, description);
        } else if (subscriberId != null) {
            success = memberPointsService.spendPoints(subscriberId, amount, description);
        } else {
            return Result.error("用户ID不能为空");
        }

        if (success) {
            return Result.ok("积分消费成功");
        }
        return Result.error("积分不足");
    }

    @GetMapping("/discount")
    public Result<Map<String, Object>> calculateDiscount(
            @RequestParam Long subscriberId,
            @RequestParam BigDecimal totalAmount) {
        BigDecimal discount = memberPointsService.calculateDiscount(subscriberId, totalAmount);
        BigDecimal finalAmount = totalAmount.subtract(discount);

        Map<String, Object> result = new HashMap<>();
        result.put("discount", discount);
        result.put("finalAmount", finalAmount);

        return Result.ok(result);
    }
}