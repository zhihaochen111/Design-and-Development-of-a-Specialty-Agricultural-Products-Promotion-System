package com.shanchi.agri.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import com.shanchi.agri.entity.Review;
import com.shanchi.agri.entity.TradeOrder;
import com.shanchi.agri.entity.User;
import com.shanchi.agri.mapper.ProductMapper;
import com.shanchi.agri.mapper.ReviewMapper;
import com.shanchi.agri.mapper.TradeOrderMapper;
import com.shanchi.agri.mapper.UserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/farmer/reviews")
@RequiredArgsConstructor
@RequireRole("FARMER")
public class FarmerReviewController {

    private final ReviewMapper reviewMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final TradeOrderMapper orderMapper;
    private final ObjectMapper objectMapper;

    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) String replied) {
        QueryWrapper<Review> qw = new QueryWrapper<Review>().eq("farmer_id", UserContext.userId());
        if (StringUtils.hasText(status)) {
            qw.eq("status", status);
        }
        if ("0".equals(replied)) {
            qw.and(w -> w.isNull("reply").or().eq("reply", ""));
        } else if ("1".equals(replied)) {
            qw.isNotNull("reply").ne("reply", "");
        }
        qw.orderByDesc("created_at");
        Page<Review> p = reviewMapper.selectPage(new Page<>(page, Math.min(size, 50)), qw);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Review r : p.getRecords()) {
            Map<String, Object> m = objectMapper.convertValue(r,
                    new TypeReference<LinkedHashMap<String, Object>>() {
                    });
            Product product = productMapper.selectById(r.getProductId());
            User buyer = userMapper.selectById(r.getUserId());
            TradeOrder order = orderMapper.selectById(r.getOrderId());
            m.put("productName", product == null ? "商品已删除" : product.getName());
            m.put("productCover", product == null ? null : product.getCover());
            m.put("buyerNickname", buyer == null ? "匿名用户" : buyer.getNickname());
            m.put("buyerAvatar", buyer == null ? null : buyer.getAvatar());
            m.put("orderNo", order == null ? null : order.getOrderNo());
            list.add(m);
        }
        return Result.ok(PageData.of(list, p.getTotal(), p.getCurrent(), p.getSize()));
    }

    /** 商家对买家评价进行文字回复 */
    @PutMapping("/{id}/reply")
    public Result<Review> reply(@PathVariable Long id, @Valid @RequestBody Requests.ReplyForm req) {
        Review review = reviewMapper.selectById(id);
        if (review == null || !review.getFarmerId().equals(UserContext.userId())) {
            throw new BizException(404, "评价不存在");
        }
        review.setReply(req.getReply().trim());
        review.setReplyAt(LocalDateTime.now());
        reviewMapper.updateById(review);
        return Result.ok(reviewMapper.selectById(id));
    }
}
