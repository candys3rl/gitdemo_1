package edu.cuit.campus.portal.service.Impl;

import edu.cuit.campus.commons.Utils.PasswordUtils;
import edu.cuit.campus.commons.response.Result;
import edu.cuit.campus.commons.response.ServiceStatus;
import edu.cuit.campus.entity.po.User;
import edu.cuit.campus.portal.service.UserService;
import edu.cuit.campus.repository.mapper.UserMapper;
import jakarta.annotation.Resource;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {
    // 使用内存存储Token（简化版，生产环境用Redis）
    private static final Map<String, Long> tokenStore = new HashMap<>();

    @Resource
    private UserMapper userMapper;

    @Override
    public int register(User user) {
        // 检查用户名是否已存在
        if (userMapper.selectByUsername(user.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 密码加密
        String encryptedPassword = PasswordUtils.hashPassword(user.getPassword());
        user.setPassword(encryptedPassword);

        // 设置创建时间
        user.setCreateTime(new Date()); // 添加这行

        return userMapper.insert(user);
    }

    @Override
    public User getByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public Result login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            return Result.fail("用户名不存在").code(401);
        }
        if (!PasswordUtils.checkPassword(password, user.getPassword())) {
            return Result.fail("密码错误").code(401);
        }
        user.setPassword(null); // 清除敏感信息
        return Result.ok(user, "登录成功").code(200);
    }

    @Override
    public void saveUserToken(Long userId, String token) {
        tokenStore.put(token, userId);
    }


    @Override
    public User getUserById(Long userId) {
        return userMapper.selectById(userId);
    }


    @Override
    public boolean validateToken(String token) {
        return token != null && tokenStore.containsKey(token);
    }

    @Override
    public boolean validateRequestToken(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        return validateToken(token);
    }
    @Override
    public User getUserByToken(String token) {
        Long userId = tokenStore.get(token);
        return userId != null ? userMapper.selectById(userId) : null;
    }

    @Override
    public void deleteToken(String token) {
        tokenStore.remove(token);
    }

    @Override
    public void invalidateToken(HttpServletRequest request) {
        // 从请求中提取token
        String token = extractTokenFromRequest(request);
        if (token != null) {
            deleteToken(token);
        }
    }


    @Override
    public User getUserByRequest(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        return getUserByToken(token);
    }

    private String extractTokenFromRequest(HttpServletRequest request) {
        // 从Cookie获取
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("AUTH_TOKEN".equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }
        return null;
    }
}