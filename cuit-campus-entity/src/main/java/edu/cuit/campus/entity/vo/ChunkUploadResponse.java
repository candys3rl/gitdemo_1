package edu.cuit.campus.entity.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChunkUploadResponse {
    private boolean success;
    private int chunkIndex;
    private String fileId;
}
