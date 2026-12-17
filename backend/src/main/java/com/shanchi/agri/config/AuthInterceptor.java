package com.shanchi.agri.config;

import com.shanchi.agri.common.BizException;
import com.shanchi.agri.common.JwtUtil;
import com.shanchi.agri.common.UserContext;
import com.shanchi.agri.entity.User;
import com.shanchi.agri.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 解析 Authorization: Bearer xxx，将当前用户放入线程上下文。
 * 未携带 token 时放行，由 RoleInterceptor 根据接口权限决定是否拒绝。
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            Long userId = jwtUtil.parseUserId(header.substring(7).trim());
            if (userId != null) {
                User user = userMapper.selectById(userId);
                if (user != null) {
                    if (user.getStatus() != null && user.getStatus() == 0) {
                        throw new BizException(403, "账号已被封禁，请联系平台管理员");
                    }
                    UserContext.set(user);
                }
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }
}
