package com.ydr.rag.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Web页面控制器（支持OAuth2登录）
 * @author ydr
 */
@Controller
public class WebController {

    @GetMapping("/")
    public String root() {
        return "redirect:/web/login";
    }

    @GetMapping("/web/login")
    public String login() {
        return "forward:/webapp/index.html";
    }

    @GetMapping("/web/index.html")
    public String index() {
        return "forward:/webapp/dashboard.html";
    }

    @GetMapping("/web/dashboard")
    public String dashboard() {
        return "forward:/webapp/dashboard.html";
    }
}
