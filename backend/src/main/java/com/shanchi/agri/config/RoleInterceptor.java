package com.shanchi.agri.config;

import com.shanchi.agri.common.BizException;
import com.shanchi.agri.common.RequireRole;
import com.shanchi.agri.common.UserContext;
import com.shanchi.agri.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod method)) {
            return true;
        }
        RequireRole require = AnnotatedElementUtils.findMergedAnnotation(method.getMethod(), RequireRole.class);
        if (require == null) {
            require = AnnotatedElementUtils.findMergedAnnotation(method.getBeanType(), RequireRole.class);
        }
        if (require == null) {
            return true;
        }
        User user = UserContext.get();
        if (user == null) {
            throw new BizException(401, "请先登录后再操作");
        }
        boolean allowed = Arrays.asList(require.value()).contains(user.getRole());
        if (!allowed) {
            throw new BizException(403, "当前账号无权访问该功能");
        }
        return true;
    }
}
