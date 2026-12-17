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
import com.shanchi.agri.entity.Banner;
import com.shanchi.agri.entity.Category;
import com.shanchi.agri.entity.Feedback;
import com.shanchi.agri.entity.News;
import com.shanchi.agri.entity.Product;
import com.shanchi.agri.entity.Review;
import com.shanchi.agri.entity.User;
import com.shanchi.agri.mapper.BannerMapper;
import com.shanchi.agri.mapper.CategoryMapper;
import com.shanchi.agri.mapper.FeedbackMapper;
import com.shanchi.agri.mapper.NewsMapper;
import com.shanchi.agri.mapper.ProductMapper;
import com.shanchi.agri.mapper.ReviewMapper;
import com.shanchi.agri.mapper.UserMapper;
import com.shanchi.agri.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@RequireRole("ADMIN")
public class AdminController {

    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final ReviewMapper reviewMapper;
    private final FeedbackMapper feedbackMapper;
    private final CategoryMapper categoryMapper;
    private final BannerMapper bannerMapper;
    private final NewsMapper newsMapper;
    private final ProductService productService;
    private final ObjectMapper objectMapper;
    private final JdbcTemplate jdbc;

    /* ======================= 用户管理 ======================= */

    @GetMapping("/users")
    public Result<Map<String, Object>> users(@RequestParam(defaultValue = "1") long page,
                                             @RequestParam(defaultValue = "10") long size,
                                             @RequestParam(required = false) String role,
                                             @RequestParam(required = false) String keyword,
                                             @RequestParam(required = false) Integer status) {
        QueryWrapper<User> qw = new QueryWrapper<>();
        if (StringUtils.hasText(role)) {
            qw.eq("role", role);
        }
        if (status != null) {
            qw.eq("status", status);
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            qw.and(w -> w.like("username", kw).or().like("nickname", kw)
                    .or().like("shop_name", kw).or().like("phone", kw));
        }
        qw.orderByDesc("created_at");
        Page<User> p = userMapper.selectPage(new Page<>(page, Math.min(size, 50)), qw);
        return Result.ok(PageData.of(p));
    }

    /** 封禁 / 解封普通用户与农户 */
    @PutMapping("/users/{id}/status")
    public Result<User> changeUserStatus(@PathVariable Long id, @Valid @RequestBody Requests.UserStatusForm req) {
        User target = userMapper.selectById(id);
        if (target == null) {
            throw new BizException(404, "用户不存在");
        }
        if (!"CONSUMER".equals(target.getRole()) && !"FARMER".equals(target.getRole())) {
            throw new BizException(400, "只能封禁或解封普通用户与农户账号");
        }
        if (req.getStatus() != 0 && req.getStatus() != 1) {
            throw new BizException(400, "状态只能为 0（封禁）或 1（正常）");
        }
        userMapper.update(null, new UpdateWrapper<User>().eq("id", id)
                .set("status", req.getStatus()).set("updated_at", LocalDateTime.now()));
        return Result.ok(userMapper.selectById(id));
    }

    /* ======================= 农户资质审核 ======================= */

    @GetMapping("/farmers")
    public Result<Map<String, Object>> farmers(@RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String farmStatus,
                                               @RequestParam(required = false) String keyword) {
        QueryWrapper<User> qw = new QueryWrapper<User>()
                .in("farm_status", List.of("PENDING", "APPROVED", "REJECTED"));
        if (StringUtils.hasText(farmStatus)) {
            qw.eq("farm_status", farmStatus);
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            qw.and(w -> w.like("username", kw).or().like("nickname", kw).or().like("shop_name", kw));
        }
        qw.orderByDesc("updated_at");
        Page<User> p = userMapper.selectPage(new Page<>(page, Math.min(size, 50)), qw);
        return Result.ok(PageData.of(p));
    }

    @PutMapping("/farmers/{id}/audit")
    public Result<User> auditFarmer(@PathVariable Long id, @Valid @RequestBody Requests.AuditForm req) {
        User target = userMapper.selectById(id);
        if (target == null) {
            throw new BizException(404, "用户不存在");
        }
        if (!StringUtils.hasText(target.getFarmStatus()) || "NONE".equals(target.getFarmStatus())) {
            throw new BizException(400, "该用户没有提交入驻申请");
        }
        if (!"PENDING".equals(target.getFarmStatus())) {
            throw new BizException(400, "该申请已审核过，不能重复审核");
        }
        String status = req.getStatus();
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new BizException(400, "审核结果只能为 APPROVED 或 REJECTED");
        }
        if ("APPROVED".equals(status) && !StringUtils.hasText(target.getShopName())) {
            throw new BizException(400, "申请缺少店铺名称，无法通过审核");
        }
        String role = "APPROVED".equals(status) ? "FARMER" : "CONSUMER";
        userMapper.update(null, new UpdateWrapper<User>().eq("id", id)
                .set("role", role)
                .set("farm_status", status)
                .set("audit_remark", req.getRemark())
                .set("updated_at", LocalDateTime.now()));
        return Result.ok(userMapper.selectById(id));
    }

    /* ======================= 农产品审核 ======================= */

    @GetMapping("/products")
    public Result<Map<String, Object>> products(@RequestParam(defaultValue = "1") long page,
                                                @RequestParam(defaultValue = "10") long size,
                                                @RequestParam(required = false) String auditStatus,
                                                @RequestParam(required = false) String keyword,
                                                @RequestParam(required = false) Long categoryId) {
        QueryWrapper<Product> qw = new QueryWrapper<>();
        if (StringUtils.hasText(auditStatus)) {
            qw.eq("audit_status", auditStatus);
        }
        if (StringUtils.hasText(keyword)) {
            qw.like("name", keyword.trim());
        }
        if (categoryId != null) {
            qw.eq("category_id", categoryId);
        }
        qw.orderByDesc("created_at");
        Page<Product> p = productMapper.selectPage(new Page<>(page, Math.min(size, 50)), qw);
        return Result.ok(PageData.of(productService.cards(p.getRecords()),
                p.getTotal(), p.getCurrent(), p.getSize()));
    }

    @PutMapping("/products/{id}/audit")
    public Result<Product> auditProduct(@PathVariable Long id, @Valid @RequestBody Requests.AuditForm req) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException(404, "商品不存在");
        }
        if (!"APPROVED".equals(req.getStatus()) && !"REJECTED".equals(req.getStatus())) {
            throw new BizException(400, "审核结果只能为 APPROVED 或 REJECTED");
        }
        Product update = new Product();
        update.setId(id);
        update.setAuditStatus(req.getStatus());
        update.setAuditRemark(req.getRemark());
        update.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(update);
        return Result.ok(productMapper.selectById(id));
    }

    /* ======================= 评价审核 ======================= */

    @GetMapping("/reviews")
    public Result<Map<String, Object>> reviews(@RequestParam(defaultValue = "1") long page,
                                               @RequestParam(defaultValue = "10") long size,
                                               @RequestParam(required = false) String status) {
        QueryWrapper<Review> qw = new QueryWrapper<>();
        if (StringUtils.hasText(status)) {
            qw.eq("status", status);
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
            User farmer = userMapper.selectById(r.getFarmerId());
            m.put("productName", product == null ? "商品已删除" : product.getName());
            m.put("productCover", product == null ? null : product.getCover());
            m.put("userNickname", buyer == null ? "匿名用户" : buyer.getNickname());
            m.put("userAvatar", buyer == null ? null : buyer.getAvatar());
            m.put("shopName", farmer == null ? "" : farmer.getShopName());
            list.add(m);
        }
        return Result.ok(PageData.of(list, p.getTotal(), p.getCurrent(), p.getSize()));
    }

    @PutMapping("/reviews/{id}/audit")
    public Result<Review> auditReview(@PathVariable Long id, @Valid @RequestBody Requests.AuditForm req) {
        Review review = reviewMapper.selectById(id);
        if (review == null) {
            throw new BizException(404, "评价不存在");
        }
        if (!"APPROVED".equals(req.getStatus()) && !"REJECTED".equals(req.getStatus())) {
            throw new BizException(400, "审核结果只能为 APPROVED 或 REJECTED");
        }
        review.setStatus(req.getStatus());
        reviewMapper.updateById(review);
        return Result.ok(reviewMapper.selectById(id));
    }

    /* ======================= 意见反馈 ======================= */

    @GetMapping("/feedbacks")
    public Result<Map<String, Object>> feedbacks(@RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "10") long size,
                                                 @RequestParam(required = false) String status) {
        QueryWrapper<Feedback> qw = new QueryWrapper<>();
        if (StringUtils.hasText(status)) {
            qw.eq("status", status);
        }
        qw.orderByDesc("created_at");
        Page<Feedback> p = feedbackMapper.selectPage(new Page<>(page, Math.min(size, 50)), qw);
        List<Map<String, Object>> list = new ArrayList<>();
        for (Feedback f : p.getRecords()) {
            Map<String, Object> m = objectMapper.convertValue(f,
                    new TypeReference<LinkedHashMap<String, Object>>() {
                    });
            User user = userMapper.selectById(f.getUserId());
            m.put("userNickname", user == null ? "匿名用户" : user.getNickname());
            m.put("username", user == null ? null : user.getUsername());
            list.add(m);
        }
        return Result.ok(PageData.of(list, p.getTotal(), p.getCurrent(), p.getSize()));
    }

    @PutMapping("/feedbacks/{id}/handle")
    public Result<Feedback> handleFeedback(@PathVariable Long id, @Valid @RequestBody Requests.ReplyForm req) {
        Feedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            throw new BizException(404, "反馈不存在");
        }
        feedback.setReply(req.getReply().trim());
        feedback.setStatus("HANDLED");
        feedback.setHandledAt(LocalDateTime.now());
        feedbackMapper.updateById(feedback);
        return Result.ok(feedbackMapper.selectById(id));
    }

    /* ======================= 分类管理 ======================= */

    @GetMapping("/categories")
    public Result<List<Category>> categories() {
        return Result.ok(categoryMapper.selectList(new QueryWrapper<Category>().orderByAsc("sort")));
    }

    @PostMapping("/categories")
    public Result<Category> createCategory(@Valid @RequestBody Requests.CategoryForm req) {
        checkCategoryName(req.getName(), null);
        Category c = new Category();
        c.setName(req.getName().trim());
        c.setIcon(req.getIcon());
        c.setSort(req.getSort() == null ? 0 : req.getSort());
        c.setStatus(req.getStatus() == null ? 1 : req.getStatus());
        c.setCreatedAt(LocalDateTime.now());
        categoryMapper.insert(c);
        return Result.ok(c);
    }

    @PutMapping("/categories/{id}")
    public Result<Category> updateCategory(@PathVariable Long id, @Valid @RequestBody Requests.CategoryForm req) {
        Category c = categoryMapper.selectById(id);
        if (c == null) {
            throw new BizException(404, "分类不存在");
        }
        checkCategoryName(req.getName(), id);
        c.setName(req.getName().trim());
        c.setIcon(req.getIcon());
        if (req.getSort() != null) {
            c.setSort(req.getSort());
        }
        if (req.getStatus() != null) {
            c.setStatus(req.getStatus());
        }
        categoryMapper.updateById(c);
        return Result.ok(categoryMapper.selectById(id));
    }

    @DeleteMapping("/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        long count = productMapper.selectCount(new QueryWrapper<Product>().eq("category_id", id));
        if (count > 0) {
            throw new BizException(400, "该分类下存在商品，无法删除，可将其停用");
        }
        categoryMapper.deleteById(id);
        return Result.ok();
    }

    private void checkCategoryName(String name, Long excludeId) {
        QueryWrapper<Category> qw = new QueryWrapper<Category>().eq("name", name.trim());
        if (excludeId != null) {
            qw.ne("id", excludeId);
        }
        if (categoryMapper.selectCount(qw) > 0) {
            throw new BizException(400, "分类名称已存在");
        }
    }

    /* ======================= 轮播图管理 ======================= */

    @GetMapping("/banners")
    public Result<List<Banner>> banners() {
        return Result.ok(bannerMapper.selectList(new QueryWrapper<Banner>().orderByAsc("sort")));
    }

    @PostMapping("/banners")
    public Result<Banner> createBanner(@Valid @RequestBody Requests.BannerForm req) {
        Banner b = new Banner();
        applyBanner(b, req);
        b.setCreatedAt(LocalDateTime.now());
        bannerMapper.insert(b);
        return Result.ok(b);
    }

    @PutMapping("/banners/{id}")
    public Result<Banner> updateBanner(@PathVariable Long id, @Valid @RequestBody Requests.BannerForm req) {
        Banner b = bannerMapper.selectById(id);
        if (b == null) {
            throw new BizException(404, "轮播图不存在");
        }
        applyBanner(b, req);
        bannerMapper.updateById(b);
        return Result.ok(bannerMapper.selectById(id));
    }

    @DeleteMapping("/banners/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        bannerMapper.deleteById(id);
        return Result.ok();
    }

    private void applyBanner(Banner b, Requests.BannerForm req) {
        b.setTitle(req.getTitle().trim());
        b.setImage(req.getImage());
        b.setLink(req.getLink());
        b.setSort(req.getSort() == null ? 0 : req.getSort());
        b.setStatus(req.getStatus() == null ? 1 : req.getStatus());
    }

    /* ======================= 新闻资讯管理 ======================= */

    @GetMapping("/news")
    public Result<Map<String, Object>> news(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String category,
                                            @RequestParam(required = false) String keyword) {
        QueryWrapper<News> qw = new QueryWrapper<>();
        if (StringUtils.hasText(category)) {
            qw.eq("category", category);
        }
        if (StringUtils.hasText(keyword)) {
            qw.like("title", keyword.trim());
        }
        qw.orderByDesc("created_at");
        Page<News> p = newsMapper.selectPage(new Page<>(page, Math.min(size, 50)), qw);
        return Result.ok(PageData.of(p));
    }

    @PostMapping("/news")
    public Result<News> createNews(@Valid @RequestBody Requests.NewsForm req) {
        News news = new News();
        applyNews(news, req);
        news.setAuthor(StringUtils.hasText(req.getAuthor()) ? req.getAuthor() : "平台编辑部");
        news.setViews(0);
        news.setCreatedAt(LocalDateTime.now());
        news.setUpdatedAt(LocalDateTime.now());
        newsMapper.insert(news);
        return Result.ok(news);
    }

    @PutMapping("/news/{id}")
    public Result<News> updateNews(@PathVariable Long id, @Valid @RequestBody Requests.NewsForm req) {
        News news = newsMapper.selectById(id);
        if (news == null) {
            throw new BizException(404, "资讯不存在");
        }
        applyNews(news, req);
        if (StringUtils.hasText(req.getAuthor())) {
            news.setAuthor(req.getAuthor());
        }
        news.setUpdatedAt(LocalDateTime.now());
        newsMapper.updateById(news);
        return Result.ok(newsMapper.selectById(id));
    }

    @DeleteMapping("/news/{id}")
    public Result<Void> deleteNews(@PathVariable Long id) {
        newsMapper.deleteById(id);
        return Result.ok();
    }

    private void applyNews(News news, Requests.NewsForm req) {
        news.setTitle(req.getTitle().trim());
        news.setCategory(req.getCategory());
        news.setCover(req.getCover());
        news.setSummary(req.getSummary());
        news.setContent(req.getContent());
        news.setStatus(req.getStatus() == null ? 1 : req.getStatus());
    }

    /* ======================= 数据大屏 ======================= */

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        Map<String, Object> overview = new LinkedHashMap<>();
        overview.put("userCount", count("SELECT COUNT(*) FROM sys_user WHERE role='CONSUMER'"));
        overview.put("farmerCount", count("SELECT COUNT(*) FROM sys_user WHERE role='FARMER'"));
        overview.put("productCount", count("SELECT COUNT(*) FROM product"));
        overview.put("orderCount", count("SELECT COUNT(*) FROM trade_order"));
        overview.put("totalSales", jdbc.queryForObject(
                "SELECT IFNULL(SUM(total_amount),0) FROM trade_order WHERE status IN ('ACCEPTED','COMPLETED')",
                BigDecimal.class));
        overview.put("pendingProductCount", count("SELECT COUNT(*) FROM product WHERE audit_status='PENDING'"));
        overview.put("pendingFarmerCount", count("SELECT COUNT(*) FROM sys_user WHERE farm_status='PENDING'"));
        overview.put("pendingReviewCount", count("SELECT COUNT(*) FROM review WHERE status='PENDING'"));
        overview.put("pendingFeedbackCount", count("SELECT COUNT(*) FROM feedback WHERE status='PENDING'"));
        overview.put("newsCount", count("SELECT COUNT(*) FROM news"));
        overview.put("messageCount", count("SELECT COUNT(*) FROM consult_message"));
        data.put("overview", overview);

        data.put("categoryPie", jdbc.query(
                "SELECT c.name AS name, COUNT(p.id) AS value FROM category c "
                        + "LEFT JOIN product p ON p.category_id=c.id AND p.audit_status='APPROVED' "
                        + "GROUP BY c.id, c.name ORDER BY c.sort",
                (rs, i) -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", rs.getString("name"));
                    m.put("value", rs.getLong("value"));
                    return m;
                }));

        YearMonth current = YearMonth.now();
        YearMonth first = current.minusMonths(5);
        Map<String, Map<String, Object>> monthMap = new HashMap<>();
        for (Map<String, Object> row : jdbc.queryForList(
                "SELECT DATE_FORMAT(created_at,'%Y-%m') AS month, COUNT(*) AS orders, "
                        + "IFNULL(SUM(total_amount),0) AS amount FROM trade_order "
                        + "WHERE created_at >= ? GROUP BY DATE_FORMAT(created_at,'%Y-%m')",
                Timestamp.valueOf(first.atDay(1).atStartOfDay()))) {
            monthMap.put(String.valueOf(row.get("month")), row);
        }
        List<Map<String, Object>> monthlyOrders = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            YearMonth ym = first.plusMonths(i);
            Map<String, Object> row = monthMap.get(ym.toString());
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("month", ym.toString());
            m.put("label", ym.getYear() + "年" + ym.getMonthValue() + "月");
            m.put("orders", row == null ? 0L : ((Number) row.get("orders")).longValue());
            m.put("amount", row == null ? BigDecimal.ZERO : row.get("amount"));
            monthlyOrders.add(m);
        }
        data.put("monthlyOrders", monthlyOrders);
        data.put("serverTime", LocalDateTime.now());
        return Result.ok(data);
    }

    private Long count(String sql) {
        Long value = jdbc.queryForObject(sql, Long.class);
        return value == null ? 0L : value;
    }
}
