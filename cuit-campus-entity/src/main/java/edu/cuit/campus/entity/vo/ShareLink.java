package edu.cuit.campus.entity.vo;

import lombok.Data;

import java.util.Date;

@Data
public class ShareLink {
    private String shareToken;
    private String shareUrl;
    private Date expiryDate;
}