package com.pos.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("member_points")
public class MemberPoints {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long subscriberId;

    private Long userId;

    private Integer points;

    private String level;

    private BigDecimal totalSpent;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public static final String LEVEL_NORMAL = "NORMAL";
    public static final String LEVEL_SILVER = "SILVER";
    public static final String LEVEL_GOLD = "GOLD";
    public static final String LEVEL_DIAMOND = "DIAMOND";

    public static String calculateLevel(BigDecimal totalSpent) {
        if (totalSpent == null) {
            return LEVEL_NORMAL;
        }
        double amount = totalSpent.doubleValue();
        if (amount >= 5000) {
            return LEVEL_DIAMOND;
        } else if (amount >= 2000) {
            return LEVEL_GOLD;
        } else if (amount >= 1000) {
            return LEVEL_SILVER;
        }
        return LEVEL_NORMAL;
    }

    public String getLevelName() {
        switch (level) {
            case LEVEL_SILVER: return "银卡会员";
            case LEVEL_GOLD: return "金卡会员";
            case LEVEL_DIAMOND: return "钻石会员";
            default: return "普通会员";
        }
    }

    public int getDiscount() {
        switch (level) {
            case LEVEL_SILVER: return 5;
            case LEVEL_GOLD: return 10;
            case LEVEL_DIAMOND: return 15;
            default: return 0;
        }
    }
}