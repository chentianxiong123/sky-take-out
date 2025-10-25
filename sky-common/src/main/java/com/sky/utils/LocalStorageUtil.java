package com.sky.utils;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Data
@AllArgsConstructor
@Slf4j
@Component
public class LocalStorageUtil {

    private static String basePath = "D:\\files\\upload\\";

    /**
     * 文件上传到本地存储
     *
     * @param bytes     文件字节数组
     * @param objectName 文件名（可以包含路径）
     * @return 文件访问路径
     */
    public String upload(byte[] bytes, String objectName) {
        // 确保基础路径存在
        ensureDirectoryExists(basePath);

        // 构建完整文件路径
        Path fullPath = Paths.get(basePath, objectName);
        File targetFile = fullPath.toFile();

        try {
            // 确保父目录存在
            ensureDirectoryExists(targetFile.getParent());

            // 写入文件
            Files.write(fullPath, bytes);

            // 构建访问路径（这里使用文件系统路径，实际应用中可能需要转换为URL）
            String accessPath = targetFile.getAbsolutePath();
            log.info("文件上传到本地: {}", accessPath);

            String fileUrl = "http://localhost:8080/static/" + objectName;

            return fileUrl;
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败: " + e.getMessage(), e);
        }
    }

    /**
     * 确保目录存在，不存在则创建
     */
    private void ensureDirectoryExists(String directoryPath) {
        if (directoryPath == null || directoryPath.isEmpty()) {
            return;
        }

        File dir = new File(directoryPath);
        if (!dir.exists()) {
            if (!dir.mkdirs()) {
                throw new RuntimeException("无法创建目录: " + directoryPath);
            }
        }
    }

    /**
     * 生成随机文件名（保持原扩展名）
     *
     * @param originalFilename 原始文件名
     * @return 随机文件名
     */
    public static String generateRandomFileName(String originalFilename) {
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new IllegalArgumentException("原始文件名不能为空");
        }

        int dotIndex = originalFilename.lastIndexOf(".");
        String extension = dotIndex > 0 ? originalFilename.substring(dotIndex) : "";
        return UUID.randomUUID().toString() + extension;
    }
}



