package com.shanwei.agri.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shanwei.agri.common.BizException;
import com.shanwei.agri.common.PageData;
import com.shanwei.agri.common.RequireRole;
import com.shanwei.agri.common.Result;
import com.shanwei.agri.common.UserContext;
import com.shanwei.agri.entity.Favorite;
import com.shanwei.agri.entity.Product;
import com.shanwei.agri.entity.ProductLike;
import com.shanwei.agri.entity.Review;
import com.shanwei.agri.entity.TraceInfo;
import com.shanwei.agri.entity.User;
import com.shanwei.agri.mapper.FavoriteMapper;
import com.shanwei.agri.mapper.ProductLikeMapper;
import com.shanwei.agri.mapper.ProductMapper;
import com.shanwei.agri.mapper.ReviewMapper;
import com.shanwei.agri.mapper.TraceInfoMapper;
import com.shanwei.agri.mapper.UserMapper;
import com.shanwei.agri.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductMapper productMapper;
    private final ProductLikeMapper likeMapper;
    private final FavoriteMapper favoriteMapper;
    private final ReviewMapper reviewMapper;
    private final TraceInfoMapper traceMapper;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    /** 商品查询接口：支持分类、关键字、排序、分页，仅返回审核通过且上架的商品 */
    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "12") long size,
                                            @RequestParam(required = false) Long categoryId,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String sort,
                                            @RequestParam(required = false) Long farmerId) {
        return Result.ok(productService.publicPage(page, Math.min(size, 100), categoryId, keyword, sort, farmerId));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(productService.detail(id, UserContext.get(), true));
    }

    /** 商品评价列表（仅审核通过的评价） */
    @GetMapping("/{id}/reviews")
    public Result<Map<String, Object>> reviews(@PathVariable Long id,
                                               @RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size) {
        Page<Review> p = reviewMapper.selectPage(new Page<>(page, Math.min(size, 50)),
                new QueryWrapper<Review>().eq("product_id", id).eq("status", "APPROVED")
                        .orderByDesc("created_at"));
        List<Long> userIds = p.getRecords().stream().map(Review::getUserId).distinct().toList();
        Map<Long, User> users = userIds.isEmpty() ? Map.of()
                : userMapper.selectBatchIds(userIds).stream().collect(Collectors.toMap(User::getId, Function.identity()));
        List<Map<String, Object>> list = new ArrayList<>();
        for (Review r : p.getRecords()) {
            Map<String, Object> m = objectMapper.convertValue(r, new TypeReference<LinkedHashMap<String, Object>>() {
            });
            User u = users.get(r.getUserId());
            m.put("userNickname", u == null ? "匿名用户" : u.getNickname());
            m.put("userAvatar", u == null ? null : u.getAvatar());
            list.add(m);
        }
        return Result.ok(PageData.of(list, p.getTotal(), p.getCurrent(), p.getSize()));
    }

    /** 溯源档案查看接口 */
    @GetMapping("/{id}/trace")
    public Result<TraceInfo> trace(@PathVariable Long id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException(404, "商品不存在");
        }
        TraceInfo trace = traceMapper.selectOne(new QueryWrapper<TraceInfo>()
                .eq("product_id", id).last("limit 1"));
        return Result.ok(trace);
    }

    /** 点赞（再次调用取消点赞） */
    @PostMapping("/{id}/like")
    @RequireRole("CONSUMER")
    public Result<Map<String, Object>> toggleLike(@PathVariable Long id) {
        User user = UserContext.require();
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException(404, "商品不存在");
        }
        ProductLike exists = likeMapper.selectOne(new QueryWrapper<ProductLike>()
                .eq("user_id", user.getId()).eq("product_id", id).last("limit 1"));
        boolean liked;
        if (exists != null) {
            likeMapper.deleteById(exists.getId());
            productMapper.update(null, new UpdateWrapper<Product>().eq("id", id)
                    .setSql("likes = GREATEST(IFNULL(likes, 0) - 1, 0)"));
            liked = false;
        } else {
            ProductLike like = new ProductLike();
            like.setUserId(user.getId());
            like.setProductId(id);
            like.setCreatedAt(LocalDateTime.now());
            likeMapper.insert(like);
            productMapper.update(null, new UpdateWrapper<Product>().eq("id", id)
                    .setSql("likes = IFNULL(likes, 0) + 1"));
            liked = true;
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("liked", liked);
        data.put("likes", productMapper.selectById(id).getLikes());
        return Result.ok(data);
    }

    /** 收藏（再次调用取消收藏） */
    @PostMapping("/{id}/favorite")
    @RequireRole("CONSUMER")
    public Result<Map<String, Object>> toggleFavorite(@PathVariable Long id) {
        User user = UserContext.require();
        if (productMapper.selectById(id) == null) {
            throw new BizException(404, "商品不存在");
        }
        Favorite exists = favoriteMapper.selectOne(new QueryWrapper<Favorite>()
                .eq("user_id", user.getId()).eq("product_id", id).last("limit 1"));
        boolean favorited;
        if (exists != null) {
            favoriteMapper.deleteById(exists.getId());
            favorited = false;
        } else {
            Favorite favorite = new Favorite();
            favorite.setUserId(user.getId());
            favorite.setProductId(id);
            favorite.setCreatedAt(LocalDateTime.now());
            favoriteMapper.insert(favorite);
            favorited = true;
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("favorited", favorited);
        return Result.ok(data);
    }
}
