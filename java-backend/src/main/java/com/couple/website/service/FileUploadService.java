package com.couple.website.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FileUploadService {
    
    @Value("${file.upload.dir:uploads}")
    private String uploadDir;
    
    @Value("${file.upload.max-size:10485760}") // 10MB
    private long maxFileSize;
    
    private static final List<String> ALLOWED_EXTENSIONS = List.of(
        "jpg", "jpeg", "png", "gif", "bmp", "webp"
    );
    
    /**
     * 上传单个文件
     * @param file 上传的文件
     * @param category 文件分类
     * @param userId 用户ID
     * @return 上传结果
     */
    public UploadResult uploadFile(MultipartFile file, String category, Long userId) {
        try {
            // 验证文件
            validateFile(file);
            
            // 创建上传目录
            String userDir = createUserDirectory(userId, category);
            
            // 生成文件名
            String fileName = generateFileName(file.getOriginalFilename());
            
            // 保存文件
            Path filePath = Paths.get(userDir, fileName);
            Files.copy(file.getInputStream(), filePath);
            
            // 生成访问URL
            String fileUrl = generateFileUrl(userId, category, fileName);
            
            return new UploadResult(true, "文件上传成功", fileName, fileUrl, file.getSize());
        } catch (Exception e) {
            return new UploadResult(false, "文件上传失败: " + e.getMessage(), null, null, 0);
        }
    }
    
    /**
     * 批量上传文件
     * @param files 上传的文件列表
     * @param category 文件分类
     * @param userId 用户ID
     * @return 批量上传结果
     */
    public BatchUploadResult uploadFiles(MultipartFile[] files, String category, Long userId) {
        List<UploadResult> results = new ArrayList<>();
        int successCount = 0;
        int failCount = 0;
        
        for (MultipartFile file : files) {
            UploadResult result = uploadFile(file, category, userId);
            results.add(result);
            
            if (result.isSuccess()) {
                successCount++;
            } else {
                failCount++;
            }
        }
        
        return new BatchUploadResult(results, successCount, failCount);
    }
    
    /**
     * 删除文件
     * @param fileName 文件名
     * @param category 文件分类
     * @param userId 用户ID
     * @return 是否删除成功
     */
    public boolean deleteFile(String fileName, String category, Long userId) {
        try {
            String userDir = getUserDirectory(userId, category);
            Path filePath = Paths.get(userDir, fileName);
            
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                return true;
            }
            return false;
        } catch (IOException e) {
            return false;
        }
    }
    
    /**
     * 获取文件信息
     * @param fileName 文件名
     * @param category 文件分类
     * @param userId 用户ID
     * @return 文件信息
     */
    public FileInfo getFileInfo(String fileName, String category, Long userId) {
        try {
            String userDir = getUserDirectory(userId, category);
            Path filePath = Paths.get(userDir, fileName);
            
            if (Files.exists(filePath)) {
                long size = Files.size(filePath);
                String contentType = Files.probeContentType(filePath);
                String fileUrl = generateFileUrl(userId, category, fileName);
                
                return new FileInfo(fileName, size, contentType, fileUrl, true);
            }
            
            return new FileInfo(fileName, 0, null, null, false);
        } catch (IOException e) {
            return new FileInfo(fileName, 0, null, null, false);
        }
    }
    
    /**
     * 验证文件
     * @param file 上传的文件
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }
        
        if (file.getSize() > maxFileSize) {
            throw new RuntimeException("文件大小超过限制");
        }
        
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new RuntimeException("文件名不能为空");
        }
        
        String extension = getFileExtension(originalFilename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new RuntimeException("不支持的文件类型");
        }
    }
    
    /**
     * 创建用户目录
     * @param userId 用户ID
     * @param category 分类
     * @return 目录路径
     */
    private String createUserDirectory(Long userId, String category) throws IOException {
        String userDir = getUserDirectory(userId, category);
        Path dirPath = Paths.get(userDir);
        
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }
        
        return userDir;
    }
    
    /**
     * 获取用户目录路径
     * @param userId 用户ID
     * @param category 分类
     * @return 目录路径
     */
    private String getUserDirectory(Long userId, String category) {
        return uploadDir + File.separator + "user_" + userId + File.separator + category;
    }
    
    /**
     * 生成文件名
     * @param originalFilename 原始文件名
     * @return 新文件名
     */
    private String generateFileName(String originalFilename) {
        String extension = getFileExtension(originalFilename);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8);
        
        return timestamp + "_" + uuid + "." + extension;
    }
    
    /**
     * 获取文件扩展名
     * @param filename 文件名
     * @return 扩展名
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf('.');
        if (lastDotIndex > 0 && lastDotIndex < filename.length() - 1) {
            return filename.substring(lastDotIndex + 1);
        }
        return "";
    }
    
    /**
     * 生成文件访问URL
     * @param userId 用户ID
     * @param category 分类
     * @param fileName 文件名
     * @return 访问URL
     */
    private String generateFileUrl(Long userId, String category, String fileName) {
        return "/api/files/user_" + userId + "/" + category + "/" + fileName;
    }
    
    /**
     * 上传结果类
     */
    public static class UploadResult {
        private final boolean success;
        private final String message;
        private final String fileName;
        private final String fileUrl;
        private final long fileSize;
        
        public UploadResult(boolean success, String message, String fileName, String fileUrl, long fileSize) {
            this.success = success;
            this.message = message;
            this.fileName = fileName;
            this.fileUrl = fileUrl;
            this.fileSize = fileSize;
        }
        
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public String getFileName() { return fileName; }
        public String getFileUrl() { return fileUrl; }
        public long getFileSize() { return fileSize; }
    }
    
    /**
     * 批量上传结果类
     */
    public static class BatchUploadResult {
        private final List<UploadResult> results;
        private final int successCount;
        private final int failCount;
        
        public BatchUploadResult(List<UploadResult> results, int successCount, int failCount) {
            this.results = results;
            this.successCount = successCount;
            this.failCount = failCount;
        }
        
        public List<UploadResult> getResults() { return results; }
        public int getSuccessCount() { return successCount; }
        public int getFailCount() { return failCount; }
        public int getTotalCount() { return successCount + failCount; }
    }
    
    /**
     * 文件信息类
     */
    public static class FileInfo {
        private final String fileName;
        private final long fileSize;
        private final String contentType;
        private final String fileUrl;
        private final boolean exists;
        
        public FileInfo(String fileName, long fileSize, String contentType, String fileUrl, boolean exists) {
            this.fileName = fileName;
            this.fileSize = fileSize;
            this.contentType = contentType;
            this.fileUrl = fileUrl;
            this.exists = exists;
        }
        
        public String getFileName() { return fileName; }
        public long getFileSize() { return fileSize; }
        public String getContentType() { return contentType; }
        public String getFileUrl() { return fileUrl; }
        public boolean isExists() { return exists; }
    }
}