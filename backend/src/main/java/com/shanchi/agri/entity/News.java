package com.shanchi.agri.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("news")
public class News {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    /** 助农新闻 / 农业科普 */
    private String category;
    private String cover;
    private String summary;
    private String content;
    private String author;
    private Integer views;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
