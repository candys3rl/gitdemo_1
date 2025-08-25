package edu.cuit.campus.entity.dto;

import lombok.Data;
import org.springframework.core.io.Resource;

@Data
public class FileDownloadResponse {
    private Resource resource;
    private String filename;
    private String contentType;
}
