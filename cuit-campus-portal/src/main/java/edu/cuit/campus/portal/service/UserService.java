package edu.cuit.campus.portal.service;

import edu.cuit.campus.commons.response.Result;
import edu.cuit.campus.entity.po.User;
import jakarta.servlet.http.HttpServletRequest;

public interface UserService {
    /**
     * 用户注册
     * @param user 用户信息
     * @return 影响行数（1：成功，0：失败）
     */
    int register(User user);

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息（null：用户不存在）
     */
    User getByUsername(String username);
    /**
     * 基于用户名和密码进行登录
     * @param username 用户名
     * @param password 登录密码
     * @return {@link Result}
     */
    Result login(String username, String password);
    /**
     * 根据用户id查找
     * @param username 用户名
     * @param password 登录密码
     * @return {@link Result}
     */

    User getUserById(Long userId);

    /**
     * 保存用户Token
     * @param userId 用户ID
     * @param token Token字符串
     */
    void saveUserToken(Long userId, String token);

    /**
     * 验证请求中的Token有效性
     * @param request HTTP请求
     * @return 是否有效
     */
    boolean validateRequestToken(HttpServletRequest request);

    /**
     * 验证Token有效性
     * @param token 要验证的Token字符串
     * @return 是否有效
     */
    boolean validateToken(String token);
    /**
     * 根据Token获取用户信息
     * @param token 用户Token
     * @return 用户信息（不含敏感信息）
     */
    User getUserByToken(String token);

    /**
     * 删除Token
     * @param token 要删除的Token
     */
    void deleteToken(String token);

    /**
     * 使Token失效
     * @param request HTTP请求
     */
    void invalidateToken(HttpServletRequest request);

    /**
     * 根据请求获取用户信息
     */
    User getUserByRequest(HttpServletRequest request);

}
