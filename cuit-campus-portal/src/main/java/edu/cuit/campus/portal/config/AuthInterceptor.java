package edu.cuit.campus.portal.config;

import edu.cuit.campus.entity.po.User;
import edu.cuit.campus.portal.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.net.URLEncoder;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final String AUTH_HEADER = "Authorization";
    private static final String TOKEN_PREFIX = "Bearer ";
    private static final String AUTH_COOKIE = "AUTH_TOKEN";

    @Autowired
    private UserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 检查是否是静态资源请求
        String uri = request.getRequestURI();
        if (uri.startsWith("/static/") && !uri.equals("/static/test.html")) {
            return true;
        }

        // 2. 检查是否已登录
        if (userService.validateRequestToken(request)) {
            return true;
        }

        // 3. 未登录则重定向到登录页
        response.sendRedirect("/static/login.html");
        return false;
    }

    private boolean isExcludedPath(String path) {
        return path.equals("/") ||
                path.equals("/login") ||
                path.equals("/home") ||  // 放行home入口
                path.equals("/register") ||
                path.endsWith("login.html") ||
                path.endsWith("register.html") ||
                // 放行静态资源但不包括test.html
                (path.startsWith("/static/") &&
                        !path.endsWith("test.html")&&
                        !path.endsWith("index.html") &&
                        !path.endsWith(".html"));
    }

    private String extractToken(HttpServletRequest request) {
        // 1. 从Header获取
        String authHeader = request.getHeader(AUTH_HEADER);
        if (authHeader != null && authHeader.startsWith(TOKEN_PREFIX)) {
            return authHeader.substring(TOKEN_PREFIX.length());
        }

        // 2. 从Cookie获取
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (AUTH_COOKIE.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        // 3. 从参数获取
        return request.getParameter("token");
    }

    private boolean isValidToken(String token) {
        return token != null && userService.validateToken(token);
    }

    private void setUserAttribute(HttpServletRequest request, String token) {
        User user = userService.getUserByToken(token);
        if (user != null) {
            request.setAttribute("currentUser", user);
        }
    }

    private void handleUnauthorized(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String requestURI = request.getRequestURI();

        // 如果是API请求，返回JSON错误
        if (requestURI.startsWith("/api/")) {
            sendUnauthorizedResponse(response);
        }
        // 如果是需要保护的HTML页面
        else if (requestURI.endsWith(".html") && !isExcludedPath(requestURI)) {
            // 重定向到登录页并携带原地址
            response.sendRedirect("/static/login.html?redirect=" + URLEncoder.encode(requestURI, "UTF-8"));
        }
        // 其他情况
        else {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }

    private void sendUnauthorizedResponse(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write("{\"code\":401,\"message\":\"未授权或token已过期\"}");
    }
}