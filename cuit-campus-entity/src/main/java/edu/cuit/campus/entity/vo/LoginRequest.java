package edu.cuit.campus.entity.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    private String username;  // 用户名（前端表单字段名需与之对应）
    private String password;  // 密码（前端表单字段名需与之对应）
}
