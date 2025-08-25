
package edu.cuit.campus.entity.dto;

import lombok.Data;
@Data
public class StorageInfo {
    private long used;
    private long total;

    public StorageInfo(long used, long total) {
        this.used = used;
        this.total = total;
    }
}