package com.shanwei.agri.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 单端口部署模式：后端 Jar 同时托管前端打包产物（classpath:/static）。
 * 访问前端 history 路由时转发到 index.html，由 Vue Router 接管；
 * /api/**、/uploads/**、/assets/** 等真实资源路径不会命中本控制器。
 */
@Controller
public class SpaForwardController {

    @GetMapping({
            "/",
            "/login", "/register",
            "/products", "/products/**",
            "/shops/**",
            "/news", "/news/**",
            "/me", "/me/**",
            "/farmer", "/farmer/**",
            "/admin", "/admin/**"
    })
    public String forwardToIndex() {
        return "forward:/index.html";
    }
}
