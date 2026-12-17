package com.shanwei.agri.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.shanwei.agri.common.BizException;
import com.shanwei.agri.common.JwtUtil;
import com.shanwei.agri.common.Result;
import com.shanwei.agri.common.UserContext;
import com.shanwei.agri.dto.Requests;
import com.shanwei.agri.entity.User;
import com.shanwei.agri.mapper.UserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody Requests.Login req) {
        User user = userMapper.selectOne(new QueryWrapper<User>().eq("username", req.getUsername().trim()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BizException(400, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(403, "账号已被封禁，请联系平台管理员");
        }
        return Result.ok(buildLoginResult(user));
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@Valid @RequestBody Requests.Register req) {
        String username = req.getUsername().trim();
        if (userMapper.selectCount(new QueryWrapper<User>().eq("username", username)) > 0) {
            throw new BizException(400, "用户名已被占用，请更换");
        }
        boolean applyFarmer = "FARMER".equalsIgnoreCase(req.getRole());
        if (applyFarmer && (!StringUtils.hasText(req.getShopName()) || !StringUtils.hasText(req.getApplyReason()))) {
            throw new BizException(400, "农户入驻需要填写店铺名称和申请理由");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setNickname(StringUtils.hasText(req.getNickname()) ? req.getNickname().trim() : username);
        user.setPhone(req.getPhone());
        user.setRole("CONSUMER");
        user.setStatus(1);
        user.setFarmStatus(applyFarmer ? "PENDING" : "NONE");
        if (applyFarmer) {
            user.setShopName(req.getShopName().trim());
            user.setApplyReason(req.getApplyReason().trim());
        }
        user.setAvatar("/assets/avatars/avatar-default.svg");
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return Result.ok(buildLoginResult(user));
    }

    @GetMapping("/me")
    public Result<User> me() {
        return Result.ok(userMapper.selectById(UserContext.userId()));
    }

    @PutMapping("/me")
    public Result<User> updateProfile(@RequestBody Requests.ProfileUpdate req) {
        User current = UserContext.require();
        User update = new User();
        update.setId(current.getId());
        if (StringUtils.hasText(req.getNickname())) {
            update.setNickname(req.getNickname().trim());
        }
        update.setPhone(req.getPhone());
        update.setEmail(req.getEmail());
        if (StringUtils.hasText(req.getAvatar())) {
            update.setAvatar(req.getAvatar());
        }
        if ("FARMER".equals(current.getRole())) {
            update.setShopDesc(req.getShopDesc());
            if (StringUtils.hasText(req.getShopLogo())) {
                update.setShopLogo(req.getShopLogo());
            }
        }
        update.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(update);
        return Result.ok(userMapper.selectById(current.getId()));
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@Valid @RequestBody Requests.PasswordUpdate req) {
        User current = UserContext.require();
        if (!passwordEncoder.matches(req.getOldPassword(), current.getPassword())) {
            throw new BizException(400, "原密码不正确");
        }
        User update = new User();
        update.setId(current.getId());
        update.setPassword(passwordEncoder.encode(req.getNewPassword()));
        update.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(update);
        return Result.ok();
    }

    /** 普通用户申请入驻成为农户，由管理员审核 */
    @PostMapping("/farmer-apply")
    public Result<User> farmerApply(@Valid @RequestBody Requests.FarmerApply req) {
        User current = UserContext.require();
        if ("FARMER".equals(current.getRole())) {
            throw new BizException(400, "您已经是入驻农户");
        }
        if ("PENDING".equals(current.getFarmStatus())) {
            throw new BizException(400, "您的入驻申请正在审核中，请耐心等待");
        }
        User update = new User();
        update.setId(current.getId());
        update.setShopName(req.getShopName().trim());
        update.setShopDesc(req.getShopDesc());
        update.setApplyReason(req.getApplyReason().trim());
        update.setPhone(req.getPhone());
        update.setFarmStatus("PENDING");
        update.setAuditRemark(null);
        update.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(update);
        return Result.ok(userMapper.selectById(current.getId()));
    }

    private Map<String, Object> buildLoginResult(User user) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("token", jwtUtil.create(user.getId(), user.getRole()));
        map.put("expireHours", jwtUtil.getExpireHours());
        map.put("user", user);
        return map;
    }
}
