package com.shanwei.agri.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    @JsonIgnore
    private String password;
    private String nickname;
    private String avatar;
    private String phone;
    private String email;
    /** CONSUMER / FARMER / ADMIN */
    private String role;
    /** 1 正常 0 封禁 */
    private Integer status;
    /** NONE / PENDING / APPROVED / REJECTED */
    private String farmStatus;
    private String shopName;
    private String shopDesc;
    private String shopLogo;
    private String applyReason;
    private String auditRemark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
