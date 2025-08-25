package edu.cuit.campus.entity.po;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class User {
    private Long id;
    private String username;
    private String password;
    private String email;
    private Date createTime;
    private Integer status;
    // getters and setters
}
