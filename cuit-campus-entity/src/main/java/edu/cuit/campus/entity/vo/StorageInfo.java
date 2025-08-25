package edu.cuit.campus.entity.vo;

import lombok.Data;

@Data
public class StorageInfo {
    private long used;
    private long total;
    private double percent;
}