package com.couple.website.controller;

import com.couple.website.entity.*;
import com.couple.website.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system")
@CrossOrigin(origins = "*")
public class SystemController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private DiaryRepository diaryRepository;
    
    @Autowired
    private AnniversaryRepository anniversaryRepository;
    
    @Autowired
    private PhotoRepository photoRepository;
    
    @Autowired
    private TodoRepository todoRepository;
    
    @Autowired
    private InteractionRepository interactionRepository;
    
    /**
     * 获取系统状态信息
     * @return 系统状态
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getSystemStatus() {
        Map<String, Object> status = new HashMap<>();
        
        try {
            // 检查数据库连接
            long userCount = userRepository.count();
            status.put("database", "connected");
            status.put("userCount", userCount);
            
            // 系统运行时间
            status.put("uptime", System.currentTimeMillis());
            status.put("timestamp", LocalDateTime.now());
            
            // 版本信息
            status.put("version", "1.0.0");
            status.put("environment", "development");
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "status", status
            ));
        } catch (Exception e) {
            status.put("database", "error");
            status.put("error", e.getMessage());
            
            return ResponseEntity.ok(Map.of(
                "success", false,
                "status", status
            ));
        }
    }
    
    /**
     * 获取系统统计信息
     * @return 统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getSystemStats() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // 用户统计
            long totalUsers = userRepository.count();
            stats.put("totalUsers", totalUsers);
            
            // 内容统计
            long totalDiaries = diaryRepository.count();
            long totalAnniversaries = anniversaryRepository.count();
            long totalPhotos = photoRepository.count();
            long totalTodos = todoRepository.count();
            long totalInteractions = interactionRepository.count();
            
            stats.put("totalDiaries", totalDiaries);
            stats.put("totalAnniversaries", totalAnniversaries);
            stats.put("totalPhotos", totalPhotos);
            stats.put("totalTodos", totalTodos);
            stats.put("totalInteractions", totalInteractions);
            
            // 核心纪念日统计
            long coreAnniversaries = anniversaryRepository.countCoreAnniversaries();
            stats.put("coreAnniversaries", coreAnniversaries);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "stats", stats
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "获取统计信息失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取用户数据概览
     * @param request HTTP请求
     * @return 用户数据概览
     */
    @GetMapping("/user-overview")
    public ResponseEntity<Map<String, Object>> getUserOverview(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Map<String, Object> overview = new HashMap<>();
        
        try {
            // 用户基本信息
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                overview.put("user", Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "displayName", user.getDisplayName(),
                    "role", user.getRole().toString(),
                    "createdAt", user.getCreatedAt()
                ));
            }
            
            // 用户内容统计
            long userDiaries = diaryRepository.countByUserId(userId);
            long userPhotos = photoRepository.countByUserId(userId);
            long userTodos = todoRepository.countByUserId(userId);
            long userInteractions = interactionRepository.countByUserId(userId);
            
            overview.put("contentStats", Map.of(
                "diaries", userDiaries,
                "photos", userPhotos,
                "todos", userTodos,
                "interactions", userInteractions
            ));
            
            // 用户积分信息
            int totalPoints = interactionRepository.getTotalPointsByUserId(userId);
            int consecutiveDays = interactionRepository.getConsecutiveCheckinDays(userId);
            
            overview.put("pointsInfo", Map.of(
                "totalPoints", totalPoints,
                "consecutiveDays", consecutiveDays
            ));
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "overview", overview
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "获取用户概览失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取系统设置
     * @param request HTTP请求
     * @return 系统设置
     */
    @GetMapping("/settings")
    public ResponseEntity<Map<String, Object>> getSystemSettings(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        // 默认系统设置
        Map<String, Object> settings = new HashMap<>();
        settings.put("theme", "romantic"); // 主题设置
        settings.put("backgroundColor", "#fdf2f8"); // 背景颜色
        settings.put("primaryColor", "#ec4899"); // 主色调
        settings.put("secondaryColor", "#a855f7"); // 辅助色
        settings.put("language", "zh-CN"); // 语言设置
        settings.put("timezone", "Asia/Shanghai"); // 时区设置
        settings.put("notifications", true); // 通知设置
        settings.put("privacy", Map.of(
            "showProfile", true,
            "allowComments", true,
            "sharePhotos", false
        ));
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "settings", settings
        ));
    }
    
    /**
     * 更新系统设置
     * @param settingsRequest 设置请求
     * @param request HTTP请求
     * @return 更新结果
     */
    @PutMapping("/settings")
    public ResponseEntity<Map<String, Object>> updateSystemSettings(
            @RequestBody UpdateSettingsRequest settingsRequest,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        // 这里可以将设置保存到数据库或配置文件
        // 目前返回成功响应
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "设置更新成功",
            "settings", settingsRequest
        ));
    }
    
    /**
     * 数据备份
     * @param request HTTP请求
     * @return 备份结果
     */
    @PostMapping("/backup")
    public ResponseEntity<Map<String, Object>> backupData(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        try {
            Map<String, Object> backupData = new HashMap<>();
            
            // 备份用户数据
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                backupData.put("user", Map.of(
                    "username", user.getUsername(),
                    "displayName", user.getDisplayName(),
                    "role", user.getRole().toString(),
                    "createdAt", user.getCreatedAt()
                ));
            }
            
            // 备份日记数据
            List<Diary> diaries = diaryRepository.findByUserId(userId);
            backupData.put("diaries", diaries.stream().map(diary -> Map.of(
                "title", diary.getTitle(),
                "content", diary.getContent(),
                "mood", diary.getMood(),
                "createdAt", diary.getCreatedAt()
            )).toList());
            
            // 备份待办事项数据
            List<Todo> todos = todoRepository.findByUserId(userId);
            backupData.put("todos", todos.stream().map(todo -> Map.of(
                "title", todo.getTitle(),
                "description", todo.getDescription(),
                "type", todo.getType().toString(),
                "status", todo.getStatus().toString(),
                "createdAt", todo.getCreatedAt()
            )).toList());
            
            // 备份互动数据
            List<Interaction> interactions = interactionRepository.findByUserId(userId);
            backupData.put("interactions", interactions.stream().map(interaction -> Map.of(
                "type", interaction.getType().toString(),
                "content", interaction.getContent(),
                "points", interaction.getPoints(),
                "createdAt", interaction.getCreatedAt()
            )).toList());
            
            // 生成备份文件名
            String backupFileName = "backup_" + userId + "_" + System.currentTimeMillis() + ".json";
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "数据备份成功",
                "backupFileName", backupFileName,
                "backupData", backupData,
                "timestamp", LocalDateTime.now()
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "数据备份失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 清理系统数据
     * @param cleanupRequest 清理请求
     * @param request HTTP请求
     * @return 清理结果
     */
    @PostMapping("/cleanup")
    public ResponseEntity<Map<String, Object>> cleanupData(
            @RequestBody CleanupRequest cleanupRequest,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        try {
            Map<String, Integer> cleanupStats = new HashMap<>();
            
            // 根据请求清理不同类型的数据
            if (cleanupRequest.isCleanDiaries()) {
                // 这里可以添加清理逻辑，比如删除超过一定时间的日记
                cleanupStats.put("diariesCleaned", 0);
            }
            
            if (cleanupRequest.isCleanPhotos()) {
                // 清理照片数据
                cleanupStats.put("photosCleaned", 0);
            }
            
            if (cleanupRequest.isCleanTodos()) {
                // 清理已完成的待办事项
                cleanupStats.put("todosCleaned", 0);
            }
            
            if (cleanupRequest.isCleanInteractions()) {
                // 清理旧的互动记录
                cleanupStats.put("interactionsCleaned", 0);
            }
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "数据清理完成",
                "cleanupStats", cleanupStats
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "数据清理失败: " + e.getMessage()
            ));
        }
    }
    
    /**
     * 获取系统健康检查
     * @return 健康检查结果
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        
        try {
            // 检查数据库连接
            userRepository.count();
            health.put("database", "healthy");
            
            // 检查系统资源
            Runtime runtime = Runtime.getRuntime();
            long maxMemory = runtime.maxMemory();
            long totalMemory = runtime.totalMemory();
            long freeMemory = runtime.freeMemory();
            long usedMemory = totalMemory - freeMemory;
            
            health.put("memory", Map.of(
                "max", maxMemory,
                "total", totalMemory,
                "used", usedMemory,
                "free", freeMemory,
                "usagePercent", (double) usedMemory / totalMemory * 100
            ));
            
            health.put("status", "healthy");
            health.put("timestamp", LocalDateTime.now());
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "health", health
            ));
        } catch (Exception e) {
            health.put("status", "unhealthy");
            health.put("error", e.getMessage());
            
            return ResponseEntity.ok(Map.of(
                "success", false,
                "health", health
            ));
        }
    }
    
    // 内部类定义请求体结构
    public static class UpdateSettingsRequest {
        private String theme;
        private String backgroundColor;
        private String primaryColor;
        private String secondaryColor;
        private String language;
        private String timezone;
        private Boolean notifications;
        private Map<String, Object> privacy;
        
        // Getters and Setters
        public String getTheme() { return theme; }
        public void setTheme(String theme) { this.theme = theme; }
        public String getBackgroundColor() { return backgroundColor; }
        public void setBackgroundColor(String backgroundColor) { this.backgroundColor = backgroundColor; }
        public String getPrimaryColor() { return primaryColor; }
        public void setPrimaryColor(String primaryColor) { this.primaryColor = primaryColor; }
        public String getSecondaryColor() { return secondaryColor; }
        public void setSecondaryColor(String secondaryColor) { this.secondaryColor = secondaryColor; }
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }
        public String getTimezone() { return timezone; }
        public void setTimezone(String timezone) { this.timezone = timezone; }
        public Boolean getNotifications() { return notifications; }
        public void setNotifications(Boolean notifications) { this.notifications = notifications; }
        public Map<String, Object> getPrivacy() { return privacy; }
        public void setPrivacy(Map<String, Object> privacy) { this.privacy = privacy; }
    }
    
    public static class CleanupRequest {
        private boolean cleanDiaries;
        private boolean cleanPhotos;
        private boolean cleanTodos;
        private boolean cleanInteractions;
        
        // Getters and Setters
        public boolean isCleanDiaries() { return cleanDiaries; }
        public void setCleanDiaries(boolean cleanDiaries) { this.cleanDiaries = cleanDiaries; }
        public boolean isCleanPhotos() { return cleanPhotos; }
        public void setCleanPhotos(boolean cleanPhotos) { this.cleanPhotos = cleanPhotos; }
        public boolean isCleanTodos() { return cleanTodos; }
        public void setCleanTodos(boolean cleanTodos) { this.cleanTodos = cleanTodos; }
        public boolean isCleanInteractions() { return cleanInteractions; }
        public void setCleanInteractions(boolean cleanInteractions) { this.cleanInteractions = cleanInteractions; }
    }
}