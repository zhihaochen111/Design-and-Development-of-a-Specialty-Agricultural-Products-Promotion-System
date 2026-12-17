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
import com.shanwei.agri.entity.ConsultMessage;
import com.shanwei.agri.entity.Product;
import com.shanwei.agri.entity.User;
import com.shanwei.agri.mapper.ConsultMessageMapper;
import com.shanwei.agri.mapper.ProductMapper;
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
public class MessageController {

    private final ConsultMessageMapper messageMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    /** 针对特定商品向商家发起在线咨询留言 */
    @PostMapping("/products/{id}/messages")
    @RequireRole("CONSUMER")
    public Result<ConsultMessage> create(@PathVariable Long id, @Valid @RequestBody Requests.MessageForm req) {
        User user = UserContext.require();
        Product product = productMapper.selectById(id);
        if (product == null || !"APPROVED".equals(product.getAuditStatus())) {
            throw new BizException(404, "商品不存在");
        }
        ConsultMessage message = new ConsultMessage();
        message.setProductId(id);
        message.setUserId(user.getId());
        message.setFarmerId(product.getFarmerId());
        message.setContent(req.getContent().trim());
        message.setStatus("PENDING");
        message.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(message);
        return Result.ok(message);
    }

    /** 我的留言 */
    @GetMapping("/messages/my")
    @RequireRole("CONSUMER")
    public Result<Map<String, Object>> my(@RequestParam(defaultValue = "1") long page,
                                          @RequestParam(defaultValue = "10") long size) {
        Page<ConsultMessage> p = messageMapper.selectPage(new Page<>(page, Math.min(size, 50)),
                new QueryWrapper<ConsultMessage>().eq("user_id", UserContext.userId())
                        .orderByDesc("created_at"));
        List<Map<String, Object>> list = new ArrayList<>();
        for (ConsultMessage msg : p.getRecords()) {
            Map<String, Object> m = objectMapper.convertValue(msg,
                    new TypeReference<LinkedHashMap<String, Object>>() {
                    });
            Product product = productMapper.selectById(msg.getProductId());
            User farmer = userMapper.selectById(msg.getFarmerId());
            m.put("productName", product == null ? "商品已删除" : product.getName());
            m.put("productCover", product == null ? null : product.getCover());
            m.put("price", product == null ? null : product.getPrice());
            m.put("unit", product == null ? null : product.getUnit());
            m.put("shopName", farmer == null ? "" : farmer.getShopName());
            m.put("farmerName", farmer == null ? "" : farmer.getNickname());
            m.put("farmerAvatar", farmer == null ? null : farmer.getAvatar());
            list.add(m);
        }
        return Result.ok(PageData.of(list, p.getTotal(), p.getCurrent(), p.getSize()));
    }
}
