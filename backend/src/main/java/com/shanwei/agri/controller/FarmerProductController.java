package com.shanwei.agri.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shanwei.agri.common.BizException;
import com.shanwei.agri.common.PageData;
import com.shanwei.agri.common.RequireRole;
import com.shanwei.agri.common.Result;
import com.shanwei.agri.common.UserContext;
import com.shanwei.agri.dto.Requests;
import com.shanwei.agri.entity.Category;
import com.shanwei.agri.entity.Product;
import com.shanwei.agri.entity.TraceInfo;
import com.shanwei.agri.entity.TradeOrder;
import com.shanwei.agri.mapper.CategoryMapper;
import com.shanwei.agri.mapper.ProductMapper;
import com.shanwei.agri.mapper.TraceInfoMapper;
import com.shanwei.agri.mapper.TradeOrderMapper;
import com.shanwei.agri.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/farmer/products")
@RequiredArgsConstructor
@RequireRole("FARMER")
public class FarmerProductController {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final TraceInfoMapper traceMapper;
    private final TradeOrderMapper orderMapper;
    private final ProductService productService;

    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) String auditStatus) {
        QueryWrapper<Product> qw = new QueryWrapper<Product>().eq("farmer_id", UserContext.userId());
        if (StringUtils.hasText(keyword)) {
            qw.like("name", keyword.trim());
        }
        if (StringUtils.hasText(status)) {
            qw.eq("status", status);
        }
        if (StringUtils.hasText(auditStatus)) {
            qw.eq("audit_status", auditStatus);
        }
        qw.orderByDesc("created_at");
        Page<Product> p = productMapper.selectPage(new Page<>(page, Math.min(size, 50)), qw);
        return Result.ok(PageData.of(productService.cards(p.getRecords()),
                p.getTotal(), p.getCurrent(), p.getSize()));
    }

    /** 发布农产品：新建或修改后进入管理员审核，审核通过后用户端可见 */
    @PostMapping
    @Transactional
    public Result<Map<String, Object>> create(@Valid @RequestBody Requests.ProductForm req) {
        validateCategory(req.getCategoryId());
        Product product = new Product();
        applyForm(product, req);
        LocalDateTime now = LocalDateTime.now();
        product.setFarmerId(UserContext.userId());
        product.setStatus(normalizeStatus(req.getStatus(), "ON_SALE"));
        product.setAuditStatus("PENDING");
        product.setRecommend(0);
        product.setSales(0);
        product.setViews(0);
        product.setLikes(0);
        product.setCreatedAt(now);
        product.setUpdatedAt(now);
        productMapper.insert(product);
        productService.saveTrace(product.getId(), req.getTrace());
        return Result.ok(productService.detail(product.getId(), UserContext.get(), false));
    }

    @PutMapping("/{id}")
    @Transactional
    public Result<Map<String, Object>> update(@PathVariable Long id, @Valid @RequestBody Requests.ProductForm req) {
        Product old = getOwned(id);
        validateCategory(req.getCategoryId());
        Product update = new Product();
        update.setId(id);
        applyForm(update, req);
        if (StringUtils.hasText(req.getStatus())) {
            update.setStatus(normalizeStatus(req.getStatus(), old.getStatus()));
        }
        update.setAuditStatus("PENDING");
        update.setAuditRemark(null);
        update.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(update);
        productService.saveTrace(id, req.getTrace());
        return Result.ok(productService.detail(id, UserContext.get(), false));
    }

    /** 上架 / 下架 */
    @PutMapping("/{id}/status")
    public Result<Product> changeStatus(@PathVariable Long id, @Valid @RequestBody Requests.StatusForm req) {
        Product product = getOwned(id);
        if (!"ON_SALE".equals(req.getStatus()) && !"OFF_SHELF".equals(req.getStatus())) {
            throw new BizException(400, "状态只能为 ON_SALE 或 OFF_SHELF");
        }
        product.setStatus(req.getStatus());
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(product);
        return Result.ok(productMapper.selectById(id));
    }

    /** 修改库存（不改变审核状态） */
    @PutMapping("/{id}/stock")
    public Result<Product> changeStock(@PathVariable Long id, @Valid @RequestBody Requests.StockForm req) {
        Product product = getOwned(id);
        product.setStock(req.getStock());
        product.setUpdatedAt(LocalDateTime.now());
        productMapper.updateById(product);
        return Result.ok(productMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public Result<Void> delete(@PathVariable Long id) {
        getOwned(id);
        long orders = orderMapper.selectCount(new QueryWrapper<TradeOrder>().eq("product_id", id));
        if (orders > 0) {
            throw new BizException(400, "该商品已有订单，无法删除，可将其下架");
        }
        productService.deleteProductRelations(id);
        productMapper.deleteById(id);
        return Result.ok();
    }

    /** 编辑时读取完整商品与溯源档案 */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        getOwned(id);
        Map<String, Object> detail = productService.detail(id, UserContext.get(), false);
        return Result.ok(detail);
    }

    private void applyForm(Product product, Requests.ProductForm req) {
        product.setCategoryId(req.getCategoryId());
        product.setName(req.getName().trim());
        product.setSubtitle(req.getSubtitle());
        product.setCover(req.getCover());
        List<String> images = req.getImages() == null ? new ArrayList<>() : req.getImages();
        if (images.isEmpty() && StringUtils.hasText(req.getCover())) {
            images.add(req.getCover());
        }
        product.setImages(images);
        product.setPrice(req.getPrice());
        product.setOriginalPrice(req.getOriginalPrice());
        product.setUnit(req.getUnit().trim());
        product.setOrigin(req.getOrigin());
        product.setStock(req.getStock());
        product.setDescription(req.getDescription());
    }

    private String normalizeStatus(String status, String fallback) {
        if (!StringUtils.hasText(status)) {
            return fallback;
        }
        if (!"ON_SALE".equals(status) && !"OFF_SHELF".equals(status)) {
            throw new BizException(400, "商品状态不合法");
        }
        return status;
    }

    private void validateCategory(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BizException(400, "所选分类不存在");
        }
    }

    private Product getOwned(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || !product.getFarmerId().equals(UserContext.userId())) {
            throw new BizException(404, "商品不存在");
        }
        return product;
    }
}
