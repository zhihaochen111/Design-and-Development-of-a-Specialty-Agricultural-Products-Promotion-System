package com.shanwei.agri.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shanwei.agri.common.BizException;
import com.shanwei.agri.common.PageData;
import com.shanwei.agri.common.Result;
import com.shanwei.agri.entity.Banner;
import com.shanwei.agri.entity.Category;
import com.shanwei.agri.entity.News;
import com.shanwei.agri.entity.Product;
import com.shanwei.agri.entity.User;
import com.shanwei.agri.mapper.BannerMapper;
import com.shanwei.agri.mapper.CategoryMapper;
import com.shanwei.agri.mapper.NewsMapper;
import com.shanwei.agri.mapper.ProductMapper;
import com.shanwei.agri.mapper.UserMapper;
import com.shanwei.agri.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PublicController {

    private final BannerMapper bannerMapper;
    private final CategoryMapper categoryMapper;
    private final NewsMapper newsMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final ProductService productService;
    private final ObjectMapper objectMapper;

    /** 首页聚合接口：轮播图、分类、推荐商品、最新资讯、平台数据 */
    @GetMapping("/home")
    public Result<Map<String, Object>> home() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("banners", bannerMapper.selectList(new QueryWrapper<Banner>()
                .eq("status", 1).orderByAsc("sort").orderByDesc("id")));
        data.put("categories", categoryMapper.selectList(new QueryWrapper<Category>()
                .eq("status", 1).orderByAsc("sort")));

        List<Product> hot = productMapper.selectList(new QueryWrapper<Product>()
                .eq("audit_status", "APPROVED").eq("status", "ON_SALE")
                .orderByDesc("recommend", "sales", "id").last("limit 8"));
        data.put("hotProducts", productService.cards(hot));
        List<Product> newest = productMapper.selectList(new QueryWrapper<Product>()
                .eq("audit_status", "APPROVED").eq("status", "ON_SALE")
                .orderByDesc("created_at").last("limit 4"));
        data.put("newProducts", productService.cards(newest));
        data.put("news", newsMapper.selectList(new QueryWrapper<News>()
                .eq("status", 1).orderByDesc("created_at").last("limit 4")));

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("farmerCount", userMapper.selectCount(new QueryWrapper<User>()
                .eq("role", "FARMER").eq("status", 1)));
        stats.put("productCount", productMapper.selectCount(new QueryWrapper<Product>()
                .eq("audit_status", "APPROVED").eq("status", "ON_SALE")));
        stats.put("orderCount", productMapper.selectList(new QueryWrapper<Product>()
                        .select("IFNULL(SUM(sales),0) AS sales").eq("audit_status", "APPROVED"))
                .stream().mapToInt(p -> p.getSales() == null ? 0 : p.getSales()).sum());
        data.put("stats", stats);

        List<User> farmers = userMapper.selectList(new QueryWrapper<User>()
                .eq("role", "FARMER").eq("status", 1).eq("farm_status", "APPROVED")
                .orderByDesc("id").last("limit 4"));
        List<Map<String, Object>> farmerCards = new ArrayList<>();
        for (User f : farmers) {
            Map<String, Object> m = objectMapper.convertValue(f,
                    new TypeReference<LinkedHashMap<String, Object>>() {
                    });
            m.put("productCount", productMapper.selectCount(new QueryWrapper<Product>()
                    .eq("farmer_id", f.getId()).eq("audit_status", "APPROVED").eq("status", "ON_SALE")));
            farmerCards.add(m);
        }
        data.put("farmers", farmerCards);
        return Result.ok(data);
    }

    @GetMapping("/categories")
    public Result<List<Category>> categories() {
        return Result.ok(categoryMapper.selectList(new QueryWrapper<Category>()
                .eq("status", 1).orderByAsc("sort")));
    }

    @GetMapping("/banners")
    public Result<List<Banner>> banners() {
        return Result.ok(bannerMapper.selectList(new QueryWrapper<Banner>()
                .eq("status", 1).orderByAsc("sort").orderByDesc("id")));
    }

    @GetMapping("/news")
    public Result<Map<String, Object>> news(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "8") long size,
                                            @RequestParam(required = false) String category,
                                            @RequestParam(required = false) String keyword) {
        QueryWrapper<News> qw = new QueryWrapper<News>().eq("status", 1);
        if (StringUtils.hasText(category)) {
            qw.eq("category", category);
        }
        if (StringUtils.hasText(keyword)) {
            qw.and(w -> w.like("title", keyword).or().like("summary", keyword));
        }
        qw.orderByDesc("created_at");
        Page<News> p = newsMapper.selectPage(new Page<>(page, Math.min(size, 50)), qw);
        return Result.ok(PageData.of(p));
    }

    @GetMapping("/news/{id}")
    public Result<News> newsDetail(@PathVariable Long id) {
        News news = newsMapper.selectById(id);
        if (news == null || news.getStatus() == null || news.getStatus() != 1) {
            throw new BizException(404, "资讯不存在");
        }
        newsMapper.update(null, new UpdateWrapper<News>().eq("id", id)
                .setSql("views = IFNULL(views, 0) + 1"));
        news.setViews((news.getViews() == null ? 0 : news.getViews()) + 1);
        return Result.ok(news);
    }

    /** 店铺主页：农户资料、公告、在售商品 */
    @GetMapping("/shops/{id}")
    public Result<Map<String, Object>> shop(@PathVariable Long id) {
        return Result.ok(productService.shop(id));
    }
}
