package edu.cuit.campus.entity.vo;

import lombok.Data;
import org.springframework.core.io.Resource;

@Data
public class FileDownloadResponse {
    private Resource resource;
    private String contentType;
    private String filename;
}