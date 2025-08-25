package edu.cuit.campus.entity.po;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 用户文件实体类
 */
@Getter
@Setter
public class UserFile {
    private Long id;
    private Long userId;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    private Date uploadTime;
    private Long parentId;
    private Boolean isFolder;
    private Integer status;
    private Boolean isFavorite;
    private Boolean isDeleted;

    // 构造方法
    public UserFile() {
    }



}