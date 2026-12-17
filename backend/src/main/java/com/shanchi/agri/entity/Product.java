package com.shanchi.agri.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName(value = "product", autoResultMap = true)
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long farmerId;
    private Long categoryId;
    private String name;
    private String subtitle;
    private String cover;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;
    private BigDecimal price;
    private String originalPrice;
    private String unit;
    private String origin;
    private Integer stock;
    private Integer sales;
    private Integer views;
    private Integer likes;
    private Integer recommend;
    /** ON_SALE / OFF_SHELF */
    private String status;
    /** PENDING / APPROVED / REJECTED */
    private String auditStatus;
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String auditRemark;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
