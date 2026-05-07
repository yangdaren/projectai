package com.ydr.rag.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Web页面控制器（支持OAuth2登录）
 * @author ydr
 */
@Controller
@RequestMapping("/web")
public class WebController {

    @GetMapping("/login")
    public String login() {
        return "forward:/webapp/index.html";
    }

    @GetMapping("/index.html")
    public String index() {
        return "forward:/webapp/dashboard.html";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "forward:/webapp/dashboard.html";
    }
}
