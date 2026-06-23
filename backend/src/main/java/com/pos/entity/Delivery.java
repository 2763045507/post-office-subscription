package com.pos.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("delivery")
public class Delivery {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderItemId;
    /** 季度，如 2026Q1 */
    private String quarter;
    private String deliveryAddress;
    private Integer quantity;
    /** PENDING / DELIVERED */
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
