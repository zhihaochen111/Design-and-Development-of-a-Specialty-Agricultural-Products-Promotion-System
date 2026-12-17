package com.shanchi.agri.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shanchi.agri.common.BizException;
import com.shanchi.agri.common.PageData;
import com.shanchi.agri.common.RequireRole;
import com.shanchi.agri.common.Result;
import com.shanchi.agri.common.UserContext;
import com.shanchi.agri.dto.Requests;
import com.shanchi.agri.entity.Product;
import com.shanchi.agri.entity.TradeOrder;
import com.shanchi.agri.entity.User;
import com.shanchi.agri.mapper.ProductMapper;
import com.shanchi.agri.mapper.TradeOrderMapper;
import com.shanchi.agri.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/farmer/orders")
@RequiredArgsConstructor
@RequireRole("FARMER")
public class FarmerOrderController {

    private final TradeOrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) String keyword) {
        QueryWrapper<TradeOrder> qw = new QueryWrapper<TradeOrder>()
                .eq("farmer_id", UserContext.userId());
        if (StringUtils.hasText(status)) {
            qw.eq("status", status);
        }
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like("order_no", keyword).or().like("contact_name", keyword)
                    .or().like("contact_phone", keyword));
        }
        qw.orderByDesc("created_at");
        Page<TradeOrder> p = orderMapper.selectPage(new Page<>(page, Math.min(size, 50)), qw);
        return Result.ok(PageData.of(enrich(p.getRecords()), p.getTotal(), p.getCurrent(), p.getSize()));
    }

    /** 接单：订单状态改为已接单，同时扣减库存、累计销量 */
    @PutMapping("/{id}/accept")
    @Transactional
    public Result<Void> accept(@PathVariable Long id) {
        TradeOrder order = getOwned(id);
        if (!"PENDING".equals(order.getStatus())) {
            throw new BizException(400, "该订单当前状态不可接单");
        }
        Product product = productMapper.selectById(order.getProductId());
        if (product == null) {
            throw new BizException(404, "订单关联的商品已不存在");
        }
        int stock = product.getStock() == null ? 0 : product.getStock();
        if (stock < order.getQuantity()) {
            throw new BizException(400, "商品库存不足，当前库存 " + stock + " " + product.getUnit() + "，无法接单");
        }
        productMapper.update(null, new UpdateWrapper<Product>().eq("id", product.getId())
                .setSql("stock = stock - " + order.getQuantity() + ", sales = IFNULL(sales, 0) + " + order.getQuantity()));
        order.setStatus("ACCEPTED");
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.ok();
    }

    @PutMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestBody(required = false) Requests.ReasonForm req) {
        TradeOrder order = getOwned(id);
        if (!"PENDING".equals(order.getStatus())) {
            throw new BizException(400, "该订单当前状态不可拒绝");
        }
        order.setStatus("REJECTED");
        order.setRejectReason(req == null ? null : req.getReason());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.ok();
    }

    /** 商家标记订单完成（也可由买家确认完成） */
    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id) {
        TradeOrder order = getOwned(id);
        if (!"ACCEPTED".equals(order.getStatus())) {
            throw new BizException(400, "只有已接单的订单可以完成");
        }
        order.setStatus("COMPLETED");
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.ok();
    }

    private TradeOrder getOwned(Long id) {
        TradeOrder order = orderMapper.selectById(id);
        if (order == null || !order.getFarmerId().equals(UserContext.userId())) {
            throw new BizException(404, "订单不存在");
        }
        return order;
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
            }
            User buyer = userMapper.selectById(o.getUserId());
            if (buyer != null) {
                m.put("buyerNickname", buyer.getNickname());
                m.put("buyerAvatar", buyer.getAvatar());
            }
            list.add(m);
        }
        return list;
    }
}
