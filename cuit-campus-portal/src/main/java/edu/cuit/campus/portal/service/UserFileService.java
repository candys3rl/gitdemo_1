package edu.cuit.campus.portal.service;

import edu.cuit.campus.entity.dto.FileDownloadResponse;
import edu.cuit.campus.entity.dto.StorageInfo;
import edu.cuit.campus.entity.po.UserFile;
import edu.cuit.campus.entity.vo.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface UserFileService {
    /**
     * 上传文件
     */
    UserFile uploadFile(MultipartFile file, Long userId) throws IOException, IOException;

    /**
     * 获取用户文件列表
     */
    List<UserFile> listFilesByUser(Long userId);

    /**
     * 下载文件
     */
    UserFile getFileForDownload(Long fileId, Long userId) throws IOException;

    /**
     * 删除文件
     */
    boolean deleteFile(Long fileId, Long userId) throws IOException;

    /**
     * 获取用户已用存储空间（字节）
     */
    long getStorageUsage(Long userId);

    /**
     * 创建文件夹
     */
    UserFile createFolder(String folderName, Long userId, Long parentId);


    // 新增：收藏功能接口
    boolean toggleFavorite(Long fileId, Long userId, boolean isFavorite);

    List<UserFile> listFavoriteFiles(Long userId);

    // 新增：回收站功能接口
    boolean moveToRecycleBin(Long fileId, Long userId);

    List<UserFile> listRecycleBinFiles(Long userId);

    boolean restoreFromRecycleBin(Long fileId, Long userId);

    boolean deletePermanently(Long fileId, Long userId) throws IOException;
}