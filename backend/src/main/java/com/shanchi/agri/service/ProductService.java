package com.shanchi.agri.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shanchi.agri.common.BizException;
import com.shanchi.agri.common.PageData;
import com.shanchi.agri.dto.Requests;
import com.shanchi.agri.entity.Category;
import com.shanchi.agri.entity.ConsultMessage;
import com.shanchi.agri.entity.Favorite;
import com.shanchi.agri.entity.Notice;
import com.shanchi.agri.entity.Product;
import com.shanchi.agri.entity.ProductLike;
import com.shanchi.agri.entity.Review;
import com.shanchi.agri.entity.TraceInfo;
import com.shanchi.agri.entity.User;
import com.shanchi.agri.entity.ViewLog;
import com.shanchi.agri.mapper.CategoryMapper;
import com.shanchi.agri.mapper.ConsultMessageMapper;
import com.shanchi.agri.mapper.FavoriteMapper;
import com.shanchi.agri.mapper.NoticeMapper;
import com.shanchi.agri.mapper.ProductLikeMapper;
import com.shanchi.agri.mapper.ProductMapper;
import com.shanchi.agri.mapper.ReviewMapper;
import com.shanchi.agri.mapper.TraceInfoMapper;
import com.shanchi.agri.mapper.UserMapper;
import com.shanchi.agri.mapper.ViewLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;
    private final TraceInfoMapper traceMapper;
    private final FavoriteMapper favoriteMapper;
    private final ProductLikeMapper likeMapper;
    private final ReviewMapper reviewMapper;
    private final NoticeMapper noticeMapper;
    private final ViewLogMapper viewLogMapper;
    private final ConsultMessageMapper messageMapper;
    private final ObjectMapper objectMapper;

    /** 用户端商品列表：只展示审核通过且上架的商品 */
    public Map<String, Object> publicPage(long page, long size, Long categoryId, String keyword,
                                          String sort, Long farmerId) {
        QueryWrapper<Product> qw = new QueryWrapper<>();
        qw.eq("audit_status", "APPROVED").eq("status", "ON_SALE");
        if (categoryId != null) {
            qw.eq("category_id", categoryId);
        }
        if (farmerId != null) {
            qw.eq("farmer_id", farmerId);
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            qw.and(w -> w.like("name", kw).or().like("subtitle", kw).or().like("origin", kw));
        }
        switch (sort == null ? "recommend" : sort) {
            case "hot" -> qw.orderByDesc("sales", "views");
            case "priceAsc" -> qw.orderByAsc("price");
            case "priceDesc" -> qw.orderByDesc("price");
            case "new" -> qw.orderByDesc("created_at");
            default -> qw.orderByDesc("recommend", "sales", "id");
        }
        Page<Product> result = productMapper.selectPage(new Page<>(page, size), qw);
        List<Map<String, Object>> cards = cards(result.getRecords());
        return PageData.of(cards, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public List<Map<String, Object>> cards(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> catIds = products.stream().map(Product::getCategoryId).filter(Objects::nonNull).distinct().toList();
        List<Long> farmerIds = products.stream().map(Product::getFarmerId).filter(Objects::nonNull).distinct().toList();
        Map<Long, Category> categories = catIds.isEmpty() ? Collections.emptyMap()
                : categoryMapper.selectBatchIds(catIds).stream().collect(Collectors.toMap(Category::getId, Function.identity()));
        Map<Long, User> farmers = farmerIds.isEmpty() ? Collections.emptyMap()
                : userMapper.selectBatchIds(farmerIds).stream().collect(Collectors.toMap(User::getId, Function.identity()));
        List<Map<String, Object>> list = new ArrayList<>();
        for (Product p : products) {
            Map<String, Object> m = toMap(p);
            Category c = categories.get(p.getCategoryId());
            User f = farmers.get(p.getFarmerId());
            m.put("categoryName", c == null ? "未分类" : c.getName());
            m.put("farmerName", f == null ? "" : f.getNickname());
            m.put("shopName", f == null ? "" : f.getShopName());
            m.put("shopLogo", f == null ? null : f.getShopLogo());
            list.add(m);
        }
        return list;
    }

    private Map<String, Object> toMap(Object obj) {
        return objectMapper.convertValue(obj, new TypeReference<LinkedHashMap<String, Object>>() {
        });
    }

    public Map<String, Object> detail(Long id, User viewer, boolean countView) {
        Product p = productMapper.selectById(id);
        if (p == null) {
            throw new BizException(404, "商品不存在");
        }
        boolean visible = "APPROVED".equals(p.getAuditStatus()) && "ON_SALE".equals(p.getStatus());
        boolean privileged = viewer != null && ("ADMIN".equals(viewer.getRole())
                || Objects.equals(viewer.getId(), p.getFarmerId()));
        if (!visible && !privileged) {
            throw new BizException(404, "商品不存在或已下架");
        }
        if (countView && visible) {
            productMapper.update(null, new UpdateWrapper<Product>().eq("id", id)
                    .setSql("views = IFNULL(views, 0) + 1"));
            ViewLog log = new ViewLog();
            log.setProductId(id);
            log.setFarmerId(p.getFarmerId());
            log.setUserId(viewer == null ? null : viewer.getId());
            log.setCreatedAt(LocalDateTime.now());
            viewLogMapper.insert(log);
            p.setViews((p.getViews() == null ? 0 : p.getViews()) + 1);
        }

        Map<String, Object> m = toMap(p);
        Category c = categoryMapper.selectById(p.getCategoryId());
        User farmer = userMapper.selectById(p.getFarmerId());
        m.put("categoryName", c == null ? "未分类" : c.getName());
        m.put("farmer", farmer);
        m.put("shopName", farmer == null ? "" : farmer.getShopName());
        m.put("farmerName", farmer == null ? "" : farmer.getNickname());

        TraceInfo trace = traceMapper.selectOne(new QueryWrapper<TraceInfo>()
                .eq("product_id", id).last("limit 1"));
        m.put("trace", trace);

        boolean liked = false;
        boolean favorited = false;
        if (viewer != null) {
            liked = likeMapper.selectCount(new QueryWrapper<ProductLike>()
                    .eq("user_id", viewer.getId()).eq("product_id", id)) > 0;
            favorited = favoriteMapper.selectCount(new QueryWrapper<Favorite>()
                    .eq("user_id", viewer.getId()).eq("product_id", id)) > 0;
        }
        m.put("liked", liked);
        m.put("favorited", favorited);

        List<Review> approved = reviewMapper.selectList(new QueryWrapper<Review>()
                .eq("product_id", id).eq("status", "APPROVED"));
        m.put("reviewCount", approved.size());
        m.put("avgRating", approved.isEmpty() ? 0 : BigDecimal.valueOf(
                        approved.stream().mapToInt(r -> r.getRating() == null ? 0 : r.getRating()).average().orElse(0))
                .setScale(1, RoundingMode.HALF_UP));

        List<Notice> notices = noticeMapper.selectList(new QueryWrapper<Notice>()
                .eq("farmer_id", p.getFarmerId()).orderByDesc("created_at").last("limit 3"));
        m.put("notices", notices);
        return m;
    }

    /** 新增或编辑商品时同步维护溯源档案 */
    public void saveTrace(Long productId, Requests.TraceForm form) {
        if (form == null) {
            return;
        }
        TraceInfo t = traceMapper.selectOne(new QueryWrapper<TraceInfo>()
                .eq("product_id", productId).last("limit 1"));
        boolean create = t == null;
        if (create) {
            t = new TraceInfo();
            t.setProductId(productId);
        }
        t.setOrigin(form.getOrigin());
        t.setEnvironment(form.getEnvironment());
        t.setFertilizer(form.getFertilizer());
        t.setIrrigation(form.getIrrigation());
        t.setPestControl(form.getPestControl());
        t.setHarvestTime(form.getHarvestTime());
        t.setQualityReport(form.getQualityReport());
        t.setDescription(form.getDescription());
        t.setImages(form.getImages());
        t.setUpdatedAt(LocalDateTime.now());
        if (create) {
            t.setCreatedAt(LocalDateTime.now());
            traceMapper.insert(t);
        } else {
            traceMapper.updateById(t);
        }
    }

    public void deleteProductRelations(Long productId) {
        traceMapper.delete(new QueryWrapper<TraceInfo>().eq("product_id", productId));
        favoriteMapper.delete(new QueryWrapper<Favorite>().eq("product_id", productId));
        likeMapper.delete(new QueryWrapper<ProductLike>().eq("product_id", productId));
        messageMapper.delete(new QueryWrapper<ConsultMessage>().eq("product_id", productId));
        viewLogMapper.delete(new QueryWrapper<ViewLog>().eq("product_id", productId));
    }

    /** 店铺主页：农户信息 + 公告 + 在售商品 */
    public Map<String, Object> shop(Long farmerId) {
        User farmer = userMapper.selectById(farmerId);
        if (farmer == null || !"FARMER".equals(farmer.getRole()) || !"APPROVED".equals(farmer.getFarmStatus())) {
            throw new BizException(404, "店铺不存在");
        }
        List<Notice> notices = noticeMapper.selectList(new QueryWrapper<Notice>()
                .eq("farmer_id", farmerId).orderByDesc("created_at"));
        List<Product> products = productMapper.selectList(new QueryWrapper<Product>()
                .eq("farmer_id", farmerId).eq("audit_status", "APPROVED").eq("status", "ON_SALE")
                .orderByDesc("recommend", "sales", "id"));
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("farmer", farmer);
        m.put("notices", notices);
        m.put("products", cards(products));
        m.put("productCount", products.size());
        m.put("totalSales", products.stream().mapToInt(p -> p.getSales() == null ? 0 : p.getSales()).sum());
        return m;
    }
}
