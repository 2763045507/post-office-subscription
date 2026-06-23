package com.pos.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("publication")
public class Publication {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long publisherId;
    private String name;
    /** NEWSPAPER / MAGAZINE */
    private String type;
    private String issnCn;
    /** DAILY / WEEKLY / MONTHLY / QUARTERLY */
    private String periodType;
    private BigDecimal unitPrice;
    private String description;
    /** ACTIVE / INACTIVE */
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
