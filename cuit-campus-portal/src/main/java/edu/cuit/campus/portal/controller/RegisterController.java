package edu.cuit.campus.portal.controller;

import edu.cuit.campus.commons.response.Result;
import edu.cuit.campus.entity.po.User;
import edu.cuit.campus.entity.vo.RegisterRequest;
import edu.cuit.campus.portal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RegisterController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result register(@RequestBody RegisterRequest registerRequest) {
        // 1. 检查用户名是否已存在
        if (userService.getByUsername(registerRequest.getUsername()) != null) {
            return Result.fail("用户名已存在").code(400);
        }

        // 2. 创建用户对象
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPassword(registerRequest.getPassword());
        user.setEmail(registerRequest.getEmail());
        user.setStatus(1); // 默认激活状态

        // 3. 执行注册
        int result = userService.register(user);
        if (result > 0) {
            return Result.ok("注册成功");
        } else {
            return Result.fail("注册失败").code(500);
        }
    }
}