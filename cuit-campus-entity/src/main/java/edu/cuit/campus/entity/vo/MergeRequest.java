package edu.cuit.campus.entity.vo;

import lombok.Data;

@Data
public class MergeRequest {
    private String fileId;
    private String fileName;
    private String fileType;
    private Long parentId;
    private int totalChunks;
}