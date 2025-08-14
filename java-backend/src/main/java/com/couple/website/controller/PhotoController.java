package com.couple.website.controller;

import com.couple.website.entity.Photo;
import com.couple.website.repository.PhotoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/photos")
@CrossOrigin(origins = "*")
public class PhotoController {
    
    @Autowired
    private PhotoRepository photoRepository;
    
    @Value("${file.upload.path:uploads/photos}")
    private String uploadPath;
    
    @Value("${file.upload.max-size:10485760}")
    private long maxFileSize;
    
    /**
     * 获取所有照片
     * @param page 页码
     * @param size 每页大小
     * @param category 分类筛选
     * @param userId 用户ID筛选
     * @return 照片列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllPhotos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Long userId) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "uploadedAt"));
        Page<Photo> photoPage;
        
        if (category != null && userId != null) {
            photoPage = photoRepository.findByUserIdAndCategory(userId, category, pageable);
        } else if (category != null) {
            photoPage = photoRepository.findByCategory(category, pageable);
        } else if (userId != null) {
            photoPage = photoRepository.findByUserId(userId, pageable);
        } else {
            photoPage = photoRepository.findAll(pageable);
        }
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "photos", photoPage.getContent().stream().map(this::convertToMap).toList(),
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", photoPage.getTotalPages(),
                "totalElements", photoPage.getTotalElements(),
                "size", size
            )
        ));
    }
    
    /**
     * 获取当前用户的照片
     * @param page 页码
     * @param size 每页大小
     * @param category 分类筛选
     * @param request HTTP请求
     * @return 用户照片列表
     */
    @GetMapping("/my")
    public ResponseEntity<Map<String, Object>> getMyPhotos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String category,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "uploadedAt"));
        Page<Photo> photoPage;
        
        if (category != null) {
            photoPage = photoRepository.findByUserIdAndCategory(userId, category, pageable);
        } else {
            photoPage = photoRepository.findByUserId(userId, pageable);
        }
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "photos", photoPage.getContent().stream().map(this::convertToMap).toList(),
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", photoPage.getTotalPages(),
                "totalElements", photoPage.getTotalElements(),
                "size", size
            )
        ));
    }
    
    /**
     * 根据分类获取照片
     * @param category 分类名称
     * @param page 页码
     * @param size 每页大小
     * @return 分类照片列表
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<Map<String, Object>> getPhotosByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "uploadedAt"));
        Page<Photo> photoPage = photoRepository.findByCategory(category, pageable);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "photos", photoPage.getContent().stream().map(this::convertToMap).toList(),
            "category", category,
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", photoPage.getTotalPages(),
                "totalElements", photoPage.getTotalElements(),
                "size", size
            )
        ));
    }
    
    /**
     * 获取所有分类
     * @return 分类列表
     */
    @GetMapping("/categories")
    public ResponseEntity<Map<String, Object>> getAllCategories() {
        List<String> categories = photoRepository.findAllCategories();
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "categories", categories
        ));
    }
    
    /**
     * 搜索照片
     * @param keyword 关键词
     * @param page 页码
     * @param size 每页大小
     * @return 搜索结果
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchPhotos(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "uploadedAt"));
        Page<Photo> photoPage = photoRepository.findByDescriptionContaining(keyword, pageable);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "photos", photoPage.getContent().stream().map(this::convertToMap).toList(),
            "keyword", keyword,
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", photoPage.getTotalPages(),
                "totalElements", photoPage.getTotalElements(),
                "size", size
            )
        ));
    }
    
    /**
     * 根据ID获取照片详情
     * @param id 照片ID
     * @return 照片详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getPhotoById(@PathVariable Long id) {
        Optional<Photo> photoOpt = photoRepository.findById(id);
        
        if (photoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Photo photo = photoOpt.get();
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "photo", convertToMap(photo)
        ));
    }
    
    /**
     * 上传照片
     * @param file 照片文件
     * @param category 分类
     * @param description 描述
     * @param takenAt 拍摄时间
     * @param request HTTP请求
     * @return 上传结果
     */
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadPhoto(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false, defaultValue = "默认") String category,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String takenAt,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        // 验证文件
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "请选择要上传的文件"
            ));
        }
        
        if (file.getSize() > maxFileSize) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "文件大小超过限制（最大10MB）"
            ));
        }
        
        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "只支持图片文件"
            ));
        }
        
        try {
            // 创建上传目录
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + fileExtension;
            
            // 保存文件
            Path filePath = uploadDir.resolve(filename);
            Files.copy(file.getInputStream(), filePath);
            
            // 创建照片记录
            Photo photo = new Photo();
            photo.setUserId(userId);
            photo.setFilename(filename);
            photo.setOriginalFilename(originalFilename);
            photo.setFilePath(filePath.toString());
            photo.setCategory(category);
            photo.setDescription(description);
            photo.setUploadedAt(LocalDateTime.now());
            
            // 解析拍摄时间
            if (takenAt != null && !takenAt.trim().isEmpty()) {
                try {
                    photo.setTakenAt(LocalDateTime.parse(takenAt));
                } catch (Exception e) {
                    // 如果解析失败，使用当前时间
                    photo.setTakenAt(LocalDateTime.now());
                }
            } else {
                photo.setTakenAt(LocalDateTime.now());
            }
            
            Photo savedPhoto = photoRepository.save(photo);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "照片上传成功",
                "photo", convertToMap(savedPhoto)
            ));
            
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "success", false,
                "message", "文件上传失败：" + e.getMessage()
            ));
        }
    }
    
    /**
     * 批量上传照片
     * @param files 照片文件数组
     * @param category 分类
     * @param request HTTP请求
     * @return 批量上传结果
     */
    @PostMapping("/upload/batch")
    public ResponseEntity<Map<String, Object>> uploadPhotos(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(required = false, defaultValue = "默认") String category,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        if (files.length == 0) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "请选择要上传的文件"
            ));
        }
        
        if (files.length > 20) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "一次最多上传20张照片"
            ));
        }
        
        List<Map<String, Object>> uploadedPhotos = new java.util.ArrayList<>();
        List<String> errors = new java.util.ArrayList<>();
        
        for (MultipartFile file : files) {
            try {
                // 验证单个文件
                if (file.isEmpty()) {
                    errors.add("文件 " + file.getOriginalFilename() + " 为空");
                    continue;
                }
                
                if (file.getSize() > maxFileSize) {
                    errors.add("文件 " + file.getOriginalFilename() + " 大小超过限制");
                    continue;
                }
                
                String contentType = file.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    errors.add("文件 " + file.getOriginalFilename() + " 不是图片文件");
                    continue;
                }
                
                // 创建上传目录
                Path uploadDir = Paths.get(uploadPath);
                if (!Files.exists(uploadDir)) {
                    Files.createDirectories(uploadDir);
                }
                
                // 生成唯一文件名
                String originalFilename = file.getOriginalFilename();
                String fileExtension = "";
                if (originalFilename != null && originalFilename.contains(".")) {
                    fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
                }
                String filename = UUID.randomUUID().toString() + fileExtension;
                
                // 保存文件
                Path filePath = uploadDir.resolve(filename);
                Files.copy(file.getInputStream(), filePath);
                
                // 创建照片记录
                Photo photo = new Photo();
                photo.setUserId(userId);
                photo.setFilename(filename);
                photo.setOriginalFilename(originalFilename);
                photo.setFilePath(filePath.toString());
                photo.setCategory(category);
                photo.setTakenAt(LocalDateTime.now());
                photo.setUploadedAt(LocalDateTime.now());
                
                Photo savedPhoto = photoRepository.save(photo);
                uploadedPhotos.add(convertToMap(savedPhoto));
                
            } catch (IOException e) {
                errors.add("文件 " + file.getOriginalFilename() + " 上传失败：" + e.getMessage());
            }
        }
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "批量上传完成",
            "uploadedPhotos", uploadedPhotos,
            "uploadedCount", uploadedPhotos.size(),
            "totalCount", files.length,
            "errors", errors
        ));
    }
    
    /**
     * 更新照片信息
     * @param id 照片ID
     * @param updateRequest 更新请求
     * @param request HTTP请求
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updatePhoto(
            @PathVariable Long id,
            @RequestBody UpdatePhotoRequest updateRequest,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Optional<Photo> photoOpt = photoRepository.findById(id);
        if (photoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Photo photo = photoOpt.get();
        
        // 检查权限（只能修改自己的照片）
        if (!photo.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of(
                "success", false,
                "message", "无权限修改此照片"
            ));
        }
        
        // 更新字段
        if (updateRequest.getCategory() != null) {
            photo.setCategory(updateRequest.getCategory());
        }
        if (updateRequest.getDescription() != null) {
            photo.setDescription(updateRequest.getDescription());
        }
        if (updateRequest.getTakenAt() != null) {
            try {
                photo.setTakenAt(LocalDateTime.parse(updateRequest.getTakenAt()));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "拍摄时间格式错误"
                ));
            }
        }
        
        Photo savedPhoto = photoRepository.save(photo);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "照片信息更新成功",
            "photo", convertToMap(savedPhoto)
        ));
    }
    
    /**
     * 删除照片
     * @param id 照片ID
     * @param request HTTP请求
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deletePhoto(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Optional<Photo> photoOpt = photoRepository.findById(id);
        if (photoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Photo photo = photoOpt.get();
        
        // 检查权限（只能删除自己的照片）
        if (!photo.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of(
                "success", false,
                "message", "无权限删除此照片"
            ));
        }
        
        try {
            // 删除文件
            Path filePath = Paths.get(photo.getFilePath());
            if (Files.exists(filePath)) {
                Files.delete(filePath);
            }
            
            // 删除数据库记录
            photoRepository.delete(photo);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "照片删除成功"
            ));
            
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of(
                "success", false,
                "message", "删除照片文件失败：" + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取照片统计信息
     * @param request HTTP请求
     * @return 统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getPhotoStats(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        long totalCount = photoRepository.count();
        long myCount = photoRepository.countByUserId(userId);
        
        List<String> categories = photoRepository.findAllCategories();
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "stats", Map.of(
                "totalCount", totalCount,
                "myCount", myCount,
                "categoriesCount", categories.size(),
                "categories", categories
            )
        ));
    }
    
    /**
     * 将Photo实体转换为Map
     * @param photo 照片实体
     * @return Map格式的照片数据
     */
    private Map<String, Object> convertToMap(Photo photo) {
        return Map.of(
            "id", photo.getId(),
            "userId", photo.getUserId(),
            "filename", photo.getFilename(),
            "originalFilename", photo.getOriginalFilename() != null ? photo.getOriginalFilename() : "",
            "filePath", photo.getFilePath(),
            "category", photo.getCategory() != null ? photo.getCategory() : "默认",
            "description", photo.getDescription() != null ? photo.getDescription() : "",
            "takenAt", photo.getTakenAt(),
            "uploadedAt", photo.getUploadedAt()
        );
    }
    
    // 内部类定义请求体结构
    public static class UpdatePhotoRequest {
        private String category;
        private String description;
        private String takenAt;
        
        // Getters and Setters
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getTakenAt() { return takenAt; }
        public void setTakenAt(String takenAt) { this.takenAt = takenAt; }
    }
}