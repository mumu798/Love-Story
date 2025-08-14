package com.couple.website.controller;

import com.couple.website.entity.Diary;
import com.couple.website.repository.DiaryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/diaries")
@CrossOrigin(origins = "*")
public class DiaryController {
    
    @Autowired
    private DiaryRepository diaryRepository;
    
    /**
     * 获取所有日记（分页）
     * @param page 页码
     * @param size 每页大小
     * @param sort 排序字段
     * @return 日记列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllDiaries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sort) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, sort));
        Page<Diary> diaryPage = diaryRepository.findAll(pageable);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "diaries", diaryPage.getContent().stream().map(this::convertToMap).toList(),
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", diaryPage.getTotalPages(),
                "totalElements", diaryPage.getTotalElements(),
                "size", size
            )
        ));
    }
    
    /**
     * 根据用户ID获取日记
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @return 用户日记列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getDiariesByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Diary> diaryPage = diaryRepository.findByUserId(userId, pageable);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "diaries", diaryPage.getContent().stream().map(this::convertToMap).toList(),
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", diaryPage.getTotalPages(),
                "totalElements", diaryPage.getTotalElements(),
                "size", size
            )
        ));
    }
    
    /**
     * 根据心情标签获取日记
     * @param mood 心情标签
     * @param page 页码
     * @param size 每页大小
     * @return 日记列表
     */
    @GetMapping("/mood/{mood}")
    public ResponseEntity<Map<String, Object>> getDiariesByMood(
            @PathVariable String mood,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Diary> diaryPage = diaryRepository.findByMoodTag(mood, pageable);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "diaries", diaryPage.getContent().stream().map(this::convertToMap).toList(),
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", diaryPage.getTotalPages(),
                "totalElements", diaryPage.getTotalElements(),
                "size", size
            )
        ));
    }
    
    /**
     * 搜索日记
     * @param keyword 关键词
     * @param page 页码
     * @param size 每页大小
     * @return 搜索结果
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchDiaries(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Diary> diaryPage = diaryRepository.findByTitleContainingOrContentContaining(
            keyword, keyword, pageable);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "diaries", diaryPage.getContent().stream().map(this::convertToMap).toList(),
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", diaryPage.getTotalPages(),
                "totalElements", diaryPage.getTotalElements(),
                "size", size
            ),
            "keyword", keyword
        ));
    }
    
    /**
     * 根据ID获取日记详情
     * @param id 日记ID
     * @return 日记详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getDiaryById(@PathVariable Long id) {
        Optional<Diary> diaryOpt = diaryRepository.findById(id);
        
        if (diaryOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "diary", convertToMap(diaryOpt.get())
        ));
    }
    
    /**
     * 创建新日记
     * @param createRequest 创建请求
     * @param request HTTP请求
     * @return 创建结果
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createDiary(
            @RequestBody CreateDiaryRequest createRequest,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Diary diary = new Diary();
        diary.setUserId(userId);
        diary.setTitle(createRequest.getTitle());
        diary.setContent(createRequest.getContent());
        diary.setMoodTag(createRequest.getMoodTag());
        diary.setImageUrl(createRequest.getImageUrl());
        diary.setCreatedAt(LocalDateTime.now());
        diary.setUpdatedAt(LocalDateTime.now());
        
        Diary savedDiary = diaryRepository.save(diary);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "日记创建成功",
            "diary", convertToMap(savedDiary)
        ));
    }
    
    /**
     * 更新日记
     * @param id 日记ID
     * @param updateRequest 更新请求
     * @param request HTTP请求
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateDiary(
            @PathVariable Long id,
            @RequestBody UpdateDiaryRequest updateRequest,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Optional<Diary> diaryOpt = diaryRepository.findById(id);
        if (diaryOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Diary diary = diaryOpt.get();
        
        // 检查是否为日记作者
        if (!diary.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of(
                "success", false,
                "message", "无权限修改此日记"
            ));
        }
        
        // 更新字段
        if (updateRequest.getTitle() != null) {
            diary.setTitle(updateRequest.getTitle());
        }
        if (updateRequest.getContent() != null) {
            diary.setContent(updateRequest.getContent());
        }
        if (updateRequest.getMoodTag() != null) {
            diary.setMoodTag(updateRequest.getMoodTag());
        }
        if (updateRequest.getImageUrl() != null) {
            diary.setImageUrl(updateRequest.getImageUrl());
        }
        diary.setUpdatedAt(LocalDateTime.now());
        
        Diary savedDiary = diaryRepository.save(diary);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "日记更新成功",
            "diary", convertToMap(savedDiary)
        ));
    }
    
    /**
     * 删除日记
     * @param id 日记ID
     * @param request HTTP请求
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteDiary(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Optional<Diary> diaryOpt = diaryRepository.findById(id);
        if (diaryOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Diary diary = diaryOpt.get();
        
        // 检查是否为日记作者
        if (!diary.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of(
                "success", false,
                "message", "无权限删除此日记"
            ));
        }
        
        diaryRepository.delete(diary);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "日记删除成功"
        ));
    }
    
    /**
     * 获取我的日记
     * @param page 页码
     * @param size 每页大小
     * @param request HTTP请求
     * @return 我的日记列表
     */
    @GetMapping("/my")
    public ResponseEntity<Map<String, Object>> getMyDiaries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        return getDiariesByUser(userId, page, size);
    }
    
    /**
     * 获取最近的日记
     * @param limit 限制数量
     * @return 最近日记列表
     */
    @GetMapping("/recent")
    public ResponseEntity<Map<String, Object>> getRecentDiaries(
            @RequestParam(defaultValue = "5") int limit) {
        
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Diary> diaryPage = diaryRepository.findAll(pageable);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "diaries", diaryPage.getContent().stream().map(this::convertToMap).toList()
        ));
    }
    
    /**
     * 将Diary实体转换为Map
     * @param diary 日记实体
     * @return Map格式的日记数据
     */
    private Map<String, Object> convertToMap(Diary diary) {
        return Map.of(
            "id", diary.getId(),
            "userId", diary.getUserId(),
            "title", diary.getTitle(),
            "content", diary.getContent(),
            "moodTag", diary.getMoodTag() != null ? diary.getMoodTag() : "",
            "imageUrl", diary.getImageUrl() != null ? diary.getImageUrl() : "",
            "createdAt", diary.getCreatedAt(),
            "updatedAt", diary.getUpdatedAt()
        );
    }
    
    // 内部类定义请求体结构
    public static class CreateDiaryRequest {
        private String title;
        private String content;
        private String moodTag;
        private String imageUrl;
        
        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getMoodTag() { return moodTag; }
        public void setMoodTag(String moodTag) { this.moodTag = moodTag; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    }
    
    public static class UpdateDiaryRequest {
        private String title;
        private String content;
        private String moodTag;
        private String imageUrl;
        
        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getMoodTag() { return moodTag; }
        public void setMoodTag(String moodTag) { this.moodTag = moodTag; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    }
}