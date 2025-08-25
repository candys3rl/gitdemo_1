package edu.cuit.campus.entity.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class FileDTO {
    private Long id;
    private String fileName;
    private Long fileSize;
    private String fileType;
    private Date uploadTime;
    private Boolean isFolder;
    // 仅保留前端需要的字段，不含filePath等服务器路径
    // 新增字段：收藏状态
    private Boolean isFavorite;

    // 新增字段：回收站相关
    private Date deletedAt;
}