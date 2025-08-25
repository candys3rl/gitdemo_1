package edu.cuit.campus.portal.controller;


import edu.cuit.campus.commons.response.Result;
import edu.cuit.campus.commons.response.ServiceStatus;
import edu.cuit.campus.entity.po.User;
import edu.cuit.campus.entity.vo.LoginRequest;
import edu.cuit.campus.portal.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
public class LoginController {
    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result login(@RequestBody LoginRequest loginRequest, HttpServletResponse response) {
        Result loginResult = userService.login(loginRequest.getUsername(), loginRequest.getPassword());

        if (loginResult.status() == ServiceStatus.SUCCESS) {
            User user = (User) loginResult.data();
            String token = UUID.randomUUID().toString();

            // 设置Cookie
            Cookie authCookie = new Cookie("AUTH_TOKEN", token);
            authCookie.setHttpOnly(true);
            authCookie.setPath("/");
            authCookie.setMaxAge(30 * 60);
            response.addCookie(authCookie);

            userService.saveUserToken(user.getId(), token);

            // 明确返回redirectUrl
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("userId", user.getId());
            data.put("redirectUrl", "/static/test.html?userId=" + user.getId());

            return Result.ok(data);
        }
        return loginResult;
    }

}
