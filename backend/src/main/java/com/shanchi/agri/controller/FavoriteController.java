package com.shanchi.agri.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanchi.agri.common.PageData;
import com.shanchi.agri.common.RequireRole;
import com.shanchi.agri.common.Result;
import com.shanchi.agri.common.UserContext;
import com.shanchi.agri.entity.Favorite;
import com.shanchi.agri.entity.Product;
import com.shanchi.agri.mapper.FavoriteMapper;
import com.shanchi.agri.mapper.ProductMapper;
import com.shanchi.agri.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
@RequireRole("CONSUMER")
public class FavoriteController {

    private final FavoriteMapper favoriteMapper;
    private final ProductMapper productMapper;
    private final ProductService productService;

    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "12") long size) {
        Page<Favorite> p = favoriteMapper.selectPage(new Page<>(page, Math.min(size, 50)),
                new QueryWrapper<Favorite>().eq("user_id", UserContext.userId()).orderByDesc("created_at"));
        List<Long> ids = p.getRecords().stream().map(Favorite::getProductId).toList();
        Map<Long, Product> products = ids.isEmpty() ? Map.of()
                : productMapper.selectBatchIds(ids).stream().collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<Long, Map<String, Object>> cards = productService.cards(new ArrayList<>(products.values())).stream()
                .collect(Collectors.toMap(m -> Long.valueOf(String.valueOf(m.get("id"))), Function.identity()));
        List<Map<String, Object>> list = new ArrayList<>();
        for (Favorite f : p.getRecords()) {
            Map<String, Object> card = cards.get(f.getProductId());
            if (card != null) {
                Map<String, Object> m = new LinkedHashMap<>(card);
                m.put("favoritedAt", f.getCreatedAt());
                list.add(m);
            }
        }
        return Result.ok(PageData.of(list, p.getTotal(), p.getCurrent(), p.getSize()));
    }

    @DeleteMapping("/{productId}")
    public Result<Void> remove(@PathVariable Long productId) {
        favoriteMapper.delete(new QueryWrapper<Favorite>()
                .eq("user_id", UserContext.userId()).eq("product_id", productId));
        return Result.ok();
    }
}
