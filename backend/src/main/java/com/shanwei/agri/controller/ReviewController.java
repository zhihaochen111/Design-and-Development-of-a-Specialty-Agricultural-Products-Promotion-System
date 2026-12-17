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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewMapper reviewMapper;
    private final TradeOrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    /** 消费者对已完成订单进行图文评价 */
    @PostMapping("/orders/{orderId}/review")
    @RequireRole("CONSUMER")
    public Result<Review> create(@PathVariable Long orderId, @Valid @RequestBody Requests.ReviewForm req) {
        User user = UserContext.require();
        TradeOrder order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(user.getId())) {
            throw new BizException(404, "订单不存在");
        }
        if (!"COMPLETED".equals(order.getStatus())) {
            throw new BizException(400, "订单完成后才能进行评价");
        }
        if (reviewMapper.selectCount(new QueryWrapper<Review>().eq("order_id", orderId)) > 0) {
            throw new BizException(400, "该订单已经评价过了");
        }
        Review review = new Review();
        review.setOrderId(orderId);
        review.setProductId(order.getProductId());
        review.setUserId(user.getId());
        review.setFarmerId(order.getFarmerId());
        review.setRating(req.getRating());
        review.setContent(req.getContent().trim());
        review.setImages(req.getImages() == null ? new ArrayList<>() : req.getImages());
        review.setStatus("PENDING");
        review.setCreatedAt(LocalDateTime.now());
        reviewMapper.insert(review);
        return Result.ok(review);
    }

    /** 我的评价管理：包含待审核、已通过、被驳回的全部评价及商家回复 */
    @GetMapping("/reviews/my")
    @RequireRole("CONSUMER")
    public Result<Map<String, Object>> my(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size) {
        Page<Review> p = reviewMapper.selectPage(new Page<>(page, Math.min(size, 50)),
                new QueryWrapper<Review>().eq("user_id", UserContext.userId()).orderByDesc("created_at"));
        List<Map<String, Object>> list = new ArrayList<>();
        for (Review r : p.getRecords()) {
            Map<String, Object> m = objectMapper.convertValue(r,
                    new TypeReference<LinkedHashMap<String, Object>>() {
                    });
            Product product = productMapper.selectById(r.getProductId());
            User farmer = userMapper.selectById(r.getFarmerId());
            m.put("productName", product == null ? "商品已删除" : product.getName());
            m.put("productCover", product == null ? null : product.getCover());
            m.put("shopName", farmer == null ? "" : farmer.getShopName());
            list.add(m);
        }
        return Result.ok(PageData.of(list, p.getTotal(), p.getCurrent(), p.getSize()));
    }
}
