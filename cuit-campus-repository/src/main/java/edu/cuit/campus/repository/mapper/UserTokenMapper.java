package edu.cuit.campus.repository.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserTokenMapper {
    // 保存用户Token
    int saveToken(@Param("userId") Long userId, @Param("token") String token);

    // 根据Token获取用户ID
    Long getUserIdByToken(@Param("token") String token);

    // 删除Token
    int deleteToken(@Param("token") String token);

    // 删除用户的所有Token
    int deleteTokensByUserId(@Param("userId") Long userId);
}