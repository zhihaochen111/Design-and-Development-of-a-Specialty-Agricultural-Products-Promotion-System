package com.shanwei.agri.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName(value = "trace_info", autoResultMap = true)
public class TraceInfo {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private String origin;
    private String environment;
    private String fertilizer;
    private String irrigation;
    private String pestControl;
    private String harvestTime;
    private String qualityReport;
    private String description;
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
