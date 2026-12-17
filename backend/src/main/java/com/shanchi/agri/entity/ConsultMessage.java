package com.shanchi.agri.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("consult_message")
public class ConsultMessage {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Long userId;
    private Long farmerId;
    private String content;
    private String reply;
    private LocalDateTime replyAt;
    /** PENDING / REPLIED */
    private String status;
    private LocalDateTime createdAt;
}
