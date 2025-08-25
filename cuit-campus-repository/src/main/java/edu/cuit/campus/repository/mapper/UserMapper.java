package edu.cuit.campus.repository.mapper;

import edu.cuit.campus.entity.po.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {
    // 根据用户名查询用户
    User selectByUsername(@Param("username") String username);

    // 新增用户
    int insert(User user);

    // 根据ID查询用户
    User selectById(@Param("id") Long id);

    // 更新用户状态
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    // 更新用户密码
    int updatePassword(@Param("id") Long id, @Param("password") String newPassword);

}
