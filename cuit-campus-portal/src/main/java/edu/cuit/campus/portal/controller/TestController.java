package edu.cuit.campus.portal.controller;

import edu.cuit.campus.commons.response.Result;
import edu.cuit.campus.entity.po.User;
import edu.cuit.campus.portal.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user")  // 确保这个路径与前端请求一致
public class TestController {

    @Autowired
    private UserService userService;

    @GetMapping("/info")
    public Result getUserInfo(@RequestParam("userId") Long userId) {  // 明确指定参数名
        User user = userService.getUserById(userId);
        if (user != null) {
            user.setPassword(null);
            return Result.ok(user);
        }
        return Result.fail("用户不存在").code(404);
    }
}