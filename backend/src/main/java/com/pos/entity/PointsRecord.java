package com.pos.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("points_record")
public class PointsRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long subscriberId;

    private Long userId;

    private String type;

    private Integer amount;

    private String description;

    private Long orderId;

    private LocalDateTime createdAt;

    public static final String TYPE_EARN = "EARN";
    public static final String TYPE_SPEND = "SPEND";
    public static final String TYPE_EXPIRE = "EXPIRE";

    public String getTypeName() {
        switch (type) {
            case TYPE_EARN: return "获得积分";
            case TYPE_SPEND: return "消费积分";
            case TYPE_EXPIRE: return "积分过期";
            default: return type;
        }
    }
}