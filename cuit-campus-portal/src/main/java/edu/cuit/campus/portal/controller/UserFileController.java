package edu.cuit.campus.portal.controller;

import edu.cuit.campus.commons.response.Result;
import edu.cuit.campus.entity.dto.FileDTO;
import edu.cuit.campus.entity.po.UserFile;
import edu.cuit.campus.portal.service.UserFileService;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/files")
public class UserFileController {

    @Autowired
    private UserFileService userFileService;

    /**
     * 1. 获取用户文件列表（适配 listFilesByUser 方法）
     */
    @GetMapping
    public Result getFileList(@RequestParam Long userId) {
        try {
            List<UserFile> files = userFileService.listFilesByUser(userId);
            // 转换为前端需要的DTO（隐藏filePath等敏感信息）
            List<FileDTO> fileDTOs = files.stream().map(file -> {
                FileDTO dto = new FileDTO();
                dto.setId(file.getId());
                dto.setFileName(file.getFileName());
                dto.setFileSize(file.getFileSize());
                dto.setFileType(file.getFileType());
                dto.setUploadTime(file.getUploadTime());
                dto.setIsFolder(file.getIsFolder());
                return dto;
            }).collect(Collectors.toList());
            return Result.ok(fileDTOs);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 2. 上传文件（适配 uploadFile 方法）
     */
    @PostMapping
    public Result uploadFile(
            @RequestParam Long userId,
            @RequestParam MultipartFile file) {
        try {
            UserFile savedFile = userFileService.uploadFile(file, userId);
            return Result.ok("文件上传成功: " + savedFile.getFileName());
        } catch (IOException | IllegalArgumentException e) {
            return Result.fail("上传失败: " + e.getMessage());
        }
    }

    /**
     * 3. 下载文件
     */
    @GetMapping("/{fileId}")
    public void downloadFile(
            @PathVariable Long fileId,
            @RequestParam Long userId,
            HttpServletResponse response) {
        try {
            UserFile file = userFileService.getFileForDownload(fileId, userId);

            // 设置响应头
            response.setContentType(file.getFileType() != null ? file.getFileType() : "application/octet-stream");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" + URLEncoder.encode(file.getFileName(), "UTF-8") + "\"");

            // 写入文件流
            Path filePath = Paths.get(file.getFilePath());
            Files.copy(filePath, response.getOutputStream());
        } catch (IOException e) {
            try {
                response.sendError(404, e.getMessage());
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    /**
     * 4. 删除文件（适配 deleteFile 方法）
     */
    @DeleteMapping("/{fileId}")
    public Result deleteFile(
            @PathVariable Long fileId,
            @RequestParam Long userId) {
        try {
            boolean success = userFileService.deleteFile(fileId, userId);
            return success ? Result.ok("删除成功") : Result.fail("删除失败");
        } catch (IOException | IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 5. 创建文件夹（新增接口，适配 createFolder 方法）
     */
    @PostMapping("/folder")
    public Result createFolder(
            @RequestParam String folderName,
            @RequestParam Long userId,
            @RequestParam(required = false) Long parentId) {
        try {
            UserFile folder = userFileService.createFolder(folderName, userId, parentId);
            return Result.ok(folder, "文件夹创建成功");
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 6. 获取用户存储使用情况（新增接口，适配 getStorageUsage 方法）
     */
    @GetMapping("/storage")
    public Result getStorageUsage(@RequestParam Long userId) {
        try {
            long usage = userFileService.getStorageUsage(userId);
            return Result.ok(usage, "存储使用查询成功");
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 7. 切换文件收藏状态
     */
    @PostMapping("/{fileId}/favorite")
    public Result toggleFavorite(
            @PathVariable Long fileId,
            @RequestParam Long userId,
            @RequestParam boolean isFavorite) {
        try {
            boolean success = userFileService.toggleFavorite(fileId, userId, isFavorite);
            return success ?
                    Result.ok(isFavorite ? "文件已添加到收藏" : "文件已从收藏中移除") :
                    Result.fail("操作失败");
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 8. 获取收藏文件列表
     */
    @GetMapping("/favorites")
    public Result getFavoriteFiles(@RequestParam Long userId) {
        try {
            List<UserFile> files = userFileService.listFavoriteFiles(userId);
            List<FileDTO> fileDTOs = files.stream().map(file -> {
                FileDTO dto = new FileDTO();
                dto.setId(file.getId());
                dto.setFileName(file.getFileName());
                dto.setFileSize(file.getFileSize());
                dto.setFileType(file.getFileType());
                dto.setUploadTime(file.getUploadTime());
                dto.setIsFolder(file.getIsFolder());
                dto.setIsFavorite(true);
                return dto;
            }).collect(Collectors.toList());
            return Result.ok(fileDTOs);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 9. 获取回收站文件列表
     */
    @GetMapping("/recycle-bin")
    public Result getRecycleBinFiles(@RequestParam Long userId) {
        try {
            List<UserFile> files = userFileService.listRecycleBinFiles(userId);
            List<FileDTO> fileDTOs = files.stream().map(file -> {
                FileDTO dto = new FileDTO();
                dto.setId(file.getId());
                dto.setFileName(file.getFileName());
                dto.setFileSize(file.getFileSize());
                dto.setFileType(file.getFileType());
                dto.setUploadTime(file.getUploadTime());
                dto.setIsFolder(file.getIsFolder());// 新增删除时间
                return dto;
            }).collect(Collectors.toList());
            return Result.ok(fileDTOs);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 10. 从回收站还原文件
     */
    @PostMapping("/recycle-bin/restore/{fileId}")
    public Result restoreFile(
            @PathVariable Long fileId,
            @RequestParam Long userId) {
        try {
            boolean success = userFileService.restoreFromRecycleBin(fileId, userId);
            return success ? Result.ok("文件已还原") : Result.fail("还原失败");
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 11. 永久删除文件
     */
    @DeleteMapping("/recycle-bin/{fileId}")
    public Result deletePermanently(
            @PathVariable Long fileId,
            @RequestParam Long userId) {
        try {
            boolean success = userFileService.deletePermanently(fileId, userId);
            return success ? Result.ok("文件已永久删除") : Result.fail("删除失败");
        } catch (IOException | IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
}