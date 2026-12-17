package com.shanchi.agri.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("view_log")
public class ViewLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Long farmerId;
    private Long userId;
    private LocalDateTime createdAt;
}
