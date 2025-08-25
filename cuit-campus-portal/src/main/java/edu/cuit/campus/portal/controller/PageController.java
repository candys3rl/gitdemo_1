package edu.cuit.campus.portal.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 控制页面跳转
 */
@Controller
public class PageController {
    @GetMapping("/")
    public String index() {
        return "redirect:/static/login.html";  // 这会真正执行重定向
    }

    @GetMapping("/login")
    public String toLoginPage() {
        // 返回 "redirect:/static/login.html" 会触发浏览器重定向
        return "redirect:/static/login.html";
    }

}