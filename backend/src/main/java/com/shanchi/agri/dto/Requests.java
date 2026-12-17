package com.shanchi.agri.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 所有接口的请求体，按业务分组放在同一个文件中，便于查阅。
 */
public class Requests {

    @Data
    public static class Login {
        @NotBlank(message = "请输入用户名")
        private String username;
        @NotBlank(message = "请输入密码")
        private String password;
    }

    @Data
    public static class Register {
        @NotBlank(message = "请输入用户名")
        @Size(min = 3, max = 20, message = "用户名长度需为 3-20 位")
        private String username;
        @NotBlank(message = "请输入密码")
        @Size(min = 6, max = 32, message = "密码长度需为 6-32 位")
        private String password;
        @NotBlank(message = "请输入昵称")
        private String nickname;
        private String phone;
        /** CONSUMER 或 FARMER（农户入驻申请） */
        private String role;
        private String shopName;
        private String applyReason;
    }

    @Data
    public static class FarmerApply {
        @NotBlank(message = "请输入店铺名称")
        private String shopName;
        private String shopDesc;
        @NotBlank(message = "请填写入驻申请理由")
        private String applyReason;
        private String phone;
    }

    @Data
    public static class ProfileUpdate {
        private String nickname;
        private String phone;
        private String email;
        private String avatar;
        private String shopDesc;
        private String shopLogo;
    }

    @Data
    public static class PasswordUpdate {
        @NotBlank(message = "请输入原密码")
        private String oldPassword;
        @NotBlank(message = "请输入新密码")
        @Size(min = 6, max = 32, message = "新密码长度需为 6-32 位")
        private String newPassword;
    }

    @Data
    public static class TraceForm {
        private String origin;
        private String environment;
        private String fertilizer;
        private String irrigation;
        private String pestControl;
        private String harvestTime;
        private String qualityReport;
        private String description;
        private List<String> images;
    }

    @Data
    public static class ProductForm {
        @NotNull(message = "请选择商品分类")
        private Long categoryId;
        @NotBlank(message = "请输入商品名称")
        private String name;
        private String subtitle;
        private String cover;
        private List<String> images;
        @NotNull(message = "请输入价格")
        @DecimalMin(value = "0.01", message = "价格必须大于 0")
        private BigDecimal price;
        private String originalPrice;
        @NotBlank(message = "请输入计价单位")
        private String unit;
        private String origin;
        @NotNull(message = "请输入库存")
        @Min(value = 0, message = "库存不能为负数")
        private Integer stock;
        private String description;
        private String status;
        private TraceForm trace;
    }

    @Data
    public static class OrderForm {
        @NotNull(message = "请选择商品")
        private Long productId;
        @NotNull(message = "请输入采购数量")
        @Min(value = 1, message = "采购数量至少为 1")
        private Integer quantity;
        @NotBlank(message = "请填写联系人")
        private String contactName;
        @NotBlank(message = "请填写联系电话")
        private String contactPhone;
        @NotBlank(message = "请填写收货地址")
        private String address;
        private String remark;
    }

    @Data
    public static class ReviewForm {
        @NotNull(message = "请选择评分")
        @Min(value = 1, message = "评分最低 1 星")
        @Max(value = 5, message = "评分最高 5 星")
        private Integer rating;
        @NotBlank(message = "请填写评价内容")
        @Size(max = 1000, message = "评价内容不能超过 1000 字")
        private String content;
        private List<String> images;
    }

    @Data
    public static class MessageForm {
        @NotBlank(message = "请输入咨询内容")
        @Size(max = 500, message = "咨询内容不能超过 500 字")
        private String content;
    }

    @Data
    public static class ReplyForm {
        @NotBlank(message = "请填写回复内容")
        private String reply;
    }

    @Data
    public static class NoticeForm {
        @NotBlank(message = "请输入公告标题")
        private String title;
        @NotBlank(message = "请输入公告内容")
        private String content;
    }

    @Data
    public static class NewsForm {
        @NotBlank(message = "请输入标题")
        private String title;
        @NotBlank(message = "请选择资讯分类")
        private String category;
        private String cover;
        private String summary;
        @NotBlank(message = "请输入正文")
        private String content;
        private String author;
        private Integer status;
    }

    @Data
    public static class CategoryForm {
        @NotBlank(message = "请输入分类名称")
        private String name;
        private String icon;
        private Integer sort;
        private Integer status;
    }

    @Data
    public static class BannerForm {
        @NotBlank(message = "请输入轮播图标题")
        private String title;
        @NotBlank(message = "请上传轮播图")
        private String image;
        private String link;
        private Integer sort;
        private Integer status;
    }

    @Data
    public static class FeedbackForm {
        @NotBlank(message = "请输入意见反馈内容")
        @Size(max = 1000, message = "反馈内容不能超过 1000 字")
        private String content;
        private String contact;
    }

    @Data
    public static class AddressForm {
        @NotBlank(message = "请填写收货人")
        private String recipient;
        @NotBlank(message = "请填写联系电话")
        private String phone;
        @NotBlank(message = "请填写所在地区")
        private String region;
        @NotBlank(message = "请填写详细地址")
        private String detail;
        private Integer isDefault;
    }

    @Data
    public static class AuditForm {
        @NotBlank(message = "请选择审核结果")
        private String status;
        private String remark;
    }

    @Data
    public static class ReasonForm {
        private String reason;
    }

    @Data
    public static class StockForm {
        @NotNull(message = "请输入库存")
        @Min(value = 0, message = "库存不能为负数")
        private Integer stock;
    }

    @Data
    public static class StatusForm {
        @NotBlank(message = "请输入状态")
        private String status;
    }

    @Data
    public static class UserStatusForm {
        @NotNull(message = "请输入状态")
        private Integer status;
    }
}
