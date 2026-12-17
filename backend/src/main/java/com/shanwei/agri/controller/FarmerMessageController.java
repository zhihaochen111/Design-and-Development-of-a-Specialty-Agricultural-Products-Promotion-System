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
@RequestMapping("/api/farmer/messages")
@RequiredArgsConstructor
@RequireRole("FARMER")
public class FarmerMessageController {

    private final ConsultMessageMapper messageMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final ObjectMapper objectMapper;

    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") long page,
                                            @RequestParam(defaultValue = "10") long size,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) String keyword) {
        QueryWrapper<ConsultMessage> qw = new QueryWrapper<ConsultMessage>()
                .eq("farmer_id", UserContext.userId());
        if (StringUtils.hasText(status)) {
            qw.eq("status", status);
        }
        if (StringUtils.hasText(keyword)) {
            qw.like("content", keyword);
        }
        qw.orderByDesc("created_at");
        Page<ConsultMessage> p = messageMapper.selectPage(new Page<>(page, Math.min(size, 50)), qw);
        List<Map<String, Object>> list = new ArrayList<>();
        for (ConsultMessage msg : p.getRecords()) {
            Map<String, Object> m = objectMapper.convertValue(msg,
                    new TypeReference<LinkedHashMap<String, Object>>() {
                    });
            Product product = productMapper.selectById(msg.getProductId());
            User buyer = userMapper.selectById(msg.getUserId());
            m.put("productName", product == null ? "商品已删除" : product.getName());
            m.put("productCover", product == null ? null : product.getCover());
            m.put("price", product == null ? null : product.getPrice());
            m.put("unit", product == null ? null : product.getUnit());
            m.put("buyerNickname", buyer == null ? "匿名用户" : buyer.getNickname());
            m.put("buyerAvatar", buyer == null ? null : buyer.getAvatar());
            m.put("buyerPhone", buyer == null ? null : buyer.getPhone());
            list.add(m);
        }
        return Result.ok(PageData.of(list, p.getTotal(), p.getCurrent(), p.getSize()));
    }

    /** 回复用户在线咨询留言 */
    @PutMapping("/{id}/reply")
    public Result<ConsultMessage> reply(@PathVariable Long id, @Valid @RequestBody Requests.ReplyForm req) {
        ConsultMessage msg = messageMapper.selectById(id);
        if (msg == null || !msg.getFarmerId().equals(UserContext.userId())) {
            throw new BizException(404, "留言不存在");
        }
        msg.setReply(req.getReply().trim());
        msg.setReplyAt(LocalDateTime.now());
        msg.setStatus("REPLIED");
        messageMapper.updateById(msg);
        return Result.ok(messageMapper.selectById(id));
    }
}
