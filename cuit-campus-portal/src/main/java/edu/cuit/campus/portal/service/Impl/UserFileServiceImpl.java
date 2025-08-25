package edu.cuit.campus.portal.service.Impl;

import edu.cuit.campus.entity.po.UserFile;
import edu.cuit.campus.portal.service.UserFileService;
import edu.cuit.campus.repository.mapper.UserFileMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;

@Service
public class UserFileServiceImpl implements UserFileService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Autowired
    private UserFileMapper userFileMapper;

    @Override
    public UserFile uploadFile(MultipartFile file, Long userId) throws IOException {
        // 1. 验证参数
        if (file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        // 2. 确保上传目录存在
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        // 3. 生成唯一文件名
        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
        String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
        Path targetLocation = uploadPath.resolve(uniqueFileName);

        // 4. 保存文件
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        // 5. 保存到数据库
        UserFile userFile = new UserFile();
        userFile.setFileName(fileName);
        userFile.setFilePath(targetLocation.toString());
        userFile.setFileSize(file.getSize());
        userFile.setFileType(file.getContentType());
        userFile.setUserId(userId);
        userFile.setUploadTime(new Date());
        userFile.setIsFolder(false);
        userFile.setStatus(1);

        userFileMapper.insert(userFile); // 确保这行执行

        return userFile;
    }

    @Override
    public List<UserFile> listFilesByUser(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        return userFileMapper.selectByUserId(userId);
    }

    @Override
    public UserFile getFileForDownload(Long fileId, Long userId) throws IOException {
        if (fileId == null || userId == null) {
            throw new IllegalArgumentException("参数不能为空");
        }

        // 1. 验证文件所有权
        UserFile userFile = userFileMapper.selectByIdAndUser(fileId, userId);
        if (userFile == null) {
            throw new IOException("文件不存在或无权访问");
        }

        // 2. 验证物理文件是否存在
        if (!Files.exists(Paths.get(userFile.getFilePath()))) {
            throw new IOException("文件已丢失");
        }

        return userFile;
    }

    @Override
    public boolean deleteFile(Long fileId, Long userId) throws IOException {
        if (fileId == null || userId == null) {
            throw new IllegalArgumentException("参数不能为空");
        }

        // 1. 验证文件所有权
        UserFile userFile = userFileMapper.selectByIdAndUser(fileId, userId);
        if (userFile == null) {
            return false;
        }

        // 2. 删除物理文件（如果是文件而非文件夹）
        if (!userFile.getIsFolder()) {
            Files.deleteIfExists(Paths.get(userFile.getFilePath()));
        }

        // 3. 删除数据库记录
        userFileMapper.deleteById(fileId);
        return true;
    }

    @Override
    public long getStorageUsage(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }

        // 计算用户所有未删除文件的总大小（不包括文件夹）
        List<UserFile> files = userFileMapper.selectByUserIdAndStatus(userId, false);
        return files.stream()
                .filter(file -> !file.getIsFolder())
                .mapToLong(UserFile::getFileSize)
                .sum();
    }

    @Override
    public UserFile createFolder(String folderName, Long userId, Long parentId) {
        if (folderName == null || userId == null) {
            throw new IllegalArgumentException("参数不能为空");
        }

        // 验证同级目录下是否已存在同名文件夹
        List<UserFile> existingFolders = userFileMapper.selectByUserIdAndStatus(userId, false).stream()
                .filter(f -> f.getIsFolder() &&
                        f.getFileName().equals(folderName) &&
                        (parentId == null ? f.getParentId() == null : parentId.equals(f.getParentId())))
                .toList();

        if (!existingFolders.isEmpty()) {
            throw new IllegalArgumentException("该目录下已存在同名文件夹");
        }

        // 创建文件夹记录
        UserFile folder = new UserFile();
        folder.setUserId(userId);
        folder.setFileName(folderName);
        folder.setFilePath("");
        folder.setFileSize(0L);
        folder.setFileType("folder");
        folder.setUploadTime(new Date());
        folder.setIsFolder(true);
        folder.setParentId(parentId != null ? parentId : 0L);
        folder.setStatus(1);
        folder.setIsFavorite(false); // 新增字段
        folder.setIsDeleted(false);  // 新增字段

        userFileMapper.insert(folder);
        return folder;
    }

    // 收藏功能实现
    @Override
    public boolean toggleFavorite(Long fileId, Long userId, boolean isFavorite) {
        if (fileId == null || userId == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        // 验证文件存在性（必须未删除）
        UserFile file = userFileMapper.selectByIdAndUserAndStatus(fileId, userId, false);
        if (file == null) {
            return false;
        }
        // 更新收藏状态
        userFileMapper.updateFavoriteStatus(fileId, userId, isFavorite);
        return true;
    }

    @Override
    public List<UserFile> listFavoriteFiles(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        return userFileMapper.selectFavoritesByUserId(userId);
    }

    // 回收站功能实现
    @Override
    public boolean moveToRecycleBin(Long fileId, Long userId) {
        if (fileId == null || userId == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        // 验证文件存在性（必须未删除）
        UserFile file = userFileMapper.selectByIdAndUserAndStatus(fileId, userId, false);
        if (file == null) {
            return false;
        }
        // 移至回收站
        userFileMapper.updateDeleteStatus(fileId, userId, true, new Date());
        return true;
    }

    @Override
    public List<UserFile> listRecycleBinFiles(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        return userFileMapper.selectByUserIdAndStatus(userId, true);
    }

    @Override
    public boolean restoreFromRecycleBin(Long fileId, Long userId) {
        if (fileId == null || userId == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        // 验证文件存在性（必须已删除）
        UserFile file = userFileMapper.selectByIdAndUserAndStatus(fileId, userId, true);
        if (file == null) {
            return false;
        }
        // 从回收站还原
        userFileMapper.updateDeleteStatus(fileId, userId, false, null);
        return true;
    }

    @Override
    public boolean deletePermanently(Long fileId, Long userId) throws IOException {
        if (fileId == null || userId == null) {
            throw new IllegalArgumentException("参数不能为空");
        }
        // 验证文件所有权和删除状态（必须已删除）
        UserFile userFile = userFileMapper.selectByIdAndUserAndStatus(fileId, userId, true);
        if (userFile == null) {
            return false;
        }
        // 删除物理文件（如果是文件而非文件夹）
        if (!userFile.getIsFolder() && StringUtils.hasText(userFile.getFilePath())) {
            Files.deleteIfExists(Paths.get(userFile.getFilePath()));
        }
        // 从数据库永久删除
        userFileMapper.deleteById(fileId);
        return true;
    }
}