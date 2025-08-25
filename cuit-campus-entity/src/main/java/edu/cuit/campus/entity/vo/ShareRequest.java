package edu.cuit.campus.entity.vo;

import lombok.Data;

@Data
public class ShareRequest {
    private Long fileId;
    private Integer expiryDays;
    private String password;
}