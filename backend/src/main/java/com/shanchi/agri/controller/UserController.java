package com.shanchi.agri.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.shanchi.agri.common.Result;
import com.shanchi.agri.common.UserContext;
import com.shanchi.agri.entity.Address;
import com.shanchi.agri.entity.ConsultMessage;
import com.shanchi.agri.entity.Favorite;
import com.shanchi.agri.entity.Review;
import com.shanchi.agri.entity.TradeOrder;
import com.shanchi.agri.entity.User;
import com.shanchi.agri.mapper.AddressMapper;
import com.shanchi.agri.mapper.ConsultMessageMapper;
import com.shanchi.agri.mapper.FavoriteMapper;
import com.shanchi.agri.mapper.ReviewMapper;
import com.shanchi.agri.mapper.TradeOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final TradeOrderMapper orderMapper;
    private final FavoriteMapper favoriteMapper;
    private final ConsultMessageMapper messageMapper;
    private final ReviewMapper reviewMapper;
    private final AddressMapper addressMapper;

    /** 个人中心概览数据 */
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        User user = UserContext.require();
        Map<String, Object> data = new LinkedHashMap<>();
        long orders = orderMapper.selectCount(new QueryWrapper<TradeOrder>().eq("user_id", user.getId()));
        data.put("ordersTotal", orders);
        data.put("ordersPending", orderMapper.selectCount(new QueryWrapper<TradeOrder>()
                .eq("user_id", user.getId()).eq("status", "PENDING")));
        data.put("ordersAccepted", orderMapper.selectCount(new QueryWrapper<TradeOrder>()
                .eq("user_id", user.getId()).eq("status", "ACCEPTED")));
        data.put("ordersCompleted", orderMapper.selectCount(new QueryWrapper<TradeOrder>()
                .eq("user_id", user.getId()).eq("status", "COMPLETED")));
        data.put("favorites", favoriteMapper.selectCount(new QueryWrapper<Favorite>()
                .eq("user_id", user.getId())));
        data.put("messages", messageMapper.selectCount(new QueryWrapper<ConsultMessage>()
                .eq("user_id", user.getId())));
        data.put("reviews", reviewMapper.selectCount(new QueryWrapper<Review>()
                .eq("user_id", user.getId())));
        data.put("addresses", addressMapper.selectCount(new QueryWrapper<Address>()
                .eq("user_id", user.getId())));
        return Result.ok(data);
    }
}
