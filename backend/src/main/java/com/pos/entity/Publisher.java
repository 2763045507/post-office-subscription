package com.pos.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("publisher")
public class Publisher {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    /** NEWSPAPER / MAGAZINE */
    private String type;
    private String contactPerson;
    private String phone;
    private String address;
    private String bankAccount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
