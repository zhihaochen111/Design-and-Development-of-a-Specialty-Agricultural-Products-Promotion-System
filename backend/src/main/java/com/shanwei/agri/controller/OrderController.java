package com.shanwei.agri.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shanwei.agri.common.BizException;
import com.shanwei.agri.common.PageData;
import com.shanwei.agri.common.RequireRole;
import com.shanwei.agri.common.Result;
import com.shanwei.agri.common.UserContext;
import com.shanwei.agri.dto.Requests;
import com.shanwei.agri.entity.Product;
import com.shanwei.agri.entity.Review;
import com.shanwei.agri.entity.TradeOrder;
import com.shanwei.agri.entity.User;
import com.shanwei.agri.mapper.ProductMapper;
import com.shanwei.agri.mapper.ReviewMapper;
import com.shanwei.agri.mapper.TradeOrderMapper;
import com.shanwei.agri.mapper.UserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@RequireRole("CONSUMER")
public class OrderController {

    private final TradeOrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final ReviewMapper reviewMapper;
    private final ObjectMapper objectMapper;

    /** 提交采购意向，生成意向订单（待商家确认） */
    @PostMapping
    @Transactional
    public Result<Map<String, Object>> create(@Valid @RequestBody Requests.OrderForm req) {
        User user = UserContext.require();
        Product product = productMapper.selectById(req.getProductId());
        if (product == null || !"APPROVED".equals(product.getAuditStatus())) {
            throw new BizException(404, "商品不存在或未通过审核");
        }
        if (!"ON_SALE".equals(product.getStatus())) {
            throw new BizException(400, "该商品已下架，暂不能提交采购意向");
        }
        if (product.getStock() == null || product.getStock() < req.getQuantity()) {
            throw new BizException(400, "库存不足，当前仅剩 " + (product.getStock() == null ? 0 : product.getStock()) + " " + product.getUnit());
        }
        TradeOrder order = new TradeOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(user.getId());
        order.setFarmerId(product.getFarmerId());
        order.setProductId(product.getId());
        order.setQuantity(req.getQuantity());
        order.setUnitPrice(product.getPrice());
        order.setTotalAmount(product.getPrice().multiply(BigDecimal.valueOf(req.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP));
        order.setContactName(req.getContactName().trim());
        order.setContactPhone(req.getContactPhone().trim());
        order.setAddress(req.getAddress().trim());
        order.setRemark(req.getRemark());
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(order);
        return Result.ok(enrich(List.of(order)).get(0));
    }

    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String status) {
        QueryWrapper<TradeOrder> qw = new QueryWrapper<TradeOrder>()
                .eq("user_id", UserContext.userId());
        if (StringUtils.hasText(status)) {
            qw.eq("status", status);
        }
        qw.orderByDesc("created_at");
        Page<TradeOrder> p = orderMapper.selectPage(new Page<>(page, Math.min(size, 50)), qw);
        return Result.ok(PageData.of(enrich(p.getRecords()), p.getTotal(), p.getCurrent(), p.getSize()));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        TradeOrder order = getOwned(id);
        return Result.ok(enrich(List.of(order)).get(0));
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        TradeOrder order = getOwned(id);
        if (!"PENDING".equals(order.getStatus())) {
            throw new BizException(400, "只有待确认的订单可以取消");
        }
        order.setStatus("CANCELLED");
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.ok();
    }

    /** 买家确认收货，订单完成 */
    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        TradeOrder order = getOwned(id);
        if (!"ACCEPTED".equals(order.getStatus())) {
            throw new BizException(400, "只有商家已接单的订单可以确认完成");
        }
        order.setStatus("COMPLETED");
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.ok();
    }

    private TradeOrder getOwned(Long id) {
        TradeOrder order = orderMapper.selectById(id);
        if (order == null || !order.getUserId().equals(UserContext.userId())) {
            throw new BizException(404, "订单不存在");
        }
        return order;
    }

    private String generateOrderNo() {
        return "SC" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
    }

    private List<Map<String, Object>> enrich(List<TradeOrder> orders) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (TradeOrder o : orders) {
            Map<String, Object> m = objectMapper.convertValue(o,
                    new TypeReference<LinkedHashMap<String, Object>>() {
                    });
            Product p = productMapper.selectById(o.getProductId());
            if (p != null) {
                m.put("productName", p.getName());
                m.put("productCover", p.getCover());
                m.put("unit", p.getUnit());
                m.put("productStatus", p.getStatus());
                m.put("productAuditStatus", p.getAuditStatus());
            }
            User farmer = userMapper.selectById(o.getFarmerId());
            if (farmer != null) {
                m.put("farmerName", farmer.getNickname());
                m.put("shopName", farmer.getShopName());
                m.put("farmerPhone", farmer.getPhone());
                m.put("farmerAvatar", farmer.getAvatar());
            }
            Review review = reviewMapper.selectOne(new QueryWrapper<Review>()
                    .eq("order_id", o.getId()).last("limit 1"));
            m.put("reviewId", review == null ? null : review.getId());
            m.put("reviewStatus", review == null ? null : review.getStatus());
            list.add(m);
        }
        return list;
    }
}
