package com.couple.website.controller;

import com.couple.website.entity.Anniversary;
import com.couple.website.repository.AnniversaryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/anniversaries")
@CrossOrigin(origins = "*")
public class AnniversaryController {
    
    @Autowired
    private AnniversaryRepository anniversaryRepository;
    
    /**
     * 获取所有纪念日
     * @param page 页码
     * @param size 每页大小
     * @return 纪念日列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllAnniversaries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "date"));
        Page<Anniversary> anniversaryPage = anniversaryRepository.findAllByOrderByDateAsc(pageable);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "anniversaries", anniversaryPage.getContent().stream().map(this::convertToMap).toList(),
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", anniversaryPage.getTotalPages(),
                "totalElements", anniversaryPage.getTotalElements(),
                "size", size
            )
        ));
    }
    
    /**
     * 获取核心纪念日
     * @return 核心纪念日列表
     */
    @GetMapping("/core")
    public ResponseEntity<Map<String, Object>> getCoreAnniversaries() {
        List<Anniversary> anniversaries = anniversaryRepository.findByCoreAnniversaryTrue();
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "anniversaries", anniversaries.stream().map(this::convertToMap).toList()
        ));
    }
    
    /**
     * 获取自定义纪念日
     * @return 自定义纪念日列表
     */
    @GetMapping("/custom")
    public ResponseEntity<Map<String, Object>> getCustomAnniversaries() {
        List<Anniversary> anniversaries = anniversaryRepository.findByCoreAnniversaryFalse();
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "anniversaries", anniversaries.stream().map(this::convertToMap).toList()
        ));
    }
    
    /**
     * 获取即将到来的纪念日
     * @param days 未来天数
     * @return 即将到来的纪念日列表
     */
    @GetMapping("/upcoming")
    public ResponseEntity<Map<String, Object>> getUpcomingAnniversaries(
            @RequestParam(defaultValue = "30") int days) {
        
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(days);
        
        List<Anniversary> anniversaries = anniversaryRepository.findUpcomingAnniversaries(startDate, endDate);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "anniversaries", anniversaries.stream().map(anniversary -> {
                Map<String, Object> map = convertToMap(anniversary);
                // 计算距离天数
                long daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), anniversary.getDate());
                map.put("daysUntil", daysUntil);
                return map;
            }).toList(),
            "days", days
        ));
    }
    
    /**
     * 获取今天的纪念日
     * @return 今天的纪念日列表
     */
    @GetMapping("/today")
    public ResponseEntity<Map<String, Object>> getTodayAnniversaries() {
        LocalDate today = LocalDate.now();
        List<Anniversary> anniversaries = anniversaryRepository.findTodayAnniversaries(today);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "anniversaries", anniversaries.stream().map(this::convertToMap).toList()
        ));
    }
    
    /**
     * 获取本月纪念日
     * @return 本月纪念日列表
     */
    @GetMapping("/this-month")
    public ResponseEntity<Map<String, Object>> getThisMonthAnniversaries() {
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate endOfMonth = startOfMonth.plusMonths(1).minusDays(1);
        
        List<Anniversary> anniversaries = anniversaryRepository.findByDateBetween(startOfMonth, endOfMonth);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "anniversaries", anniversaries.stream().map(this::convertToMap).toList(),
            "month", startOfMonth.format(DateTimeFormatter.ofPattern("yyyy-MM"))
        ));
    }
    
    /**
     * 搜索纪念日
     * @param keyword 关键词
     * @return 搜索结果
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchAnniversaries(@RequestParam String keyword) {
        List<Anniversary> anniversaries = anniversaryRepository.findByTitleContaining(keyword);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "anniversaries", anniversaries.stream().map(this::convertToMap).toList(),
            "keyword", keyword
        ));
    }
    
    /**
     * 根据ID获取纪念日详情
     * @param id 纪念日ID
     * @return 纪念日详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getAnniversaryById(@PathVariable Long id) {
        Optional<Anniversary> anniversaryOpt = anniversaryRepository.findById(id);
        
        if (anniversaryOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Anniversary anniversary = anniversaryOpt.get();
        Map<String, Object> result = convertToMap(anniversary);
        
        // 计算距离天数和已过天数
        LocalDate today = LocalDate.now();
        long daysUntil = ChronoUnit.DAYS.between(today, anniversary.getDate());
        long daysPassed = ChronoUnit.DAYS.between(anniversary.getDate(), today);
        
        result.put("daysUntil", daysUntil);
        result.put("daysPassed", daysPassed);
        result.put("isToday", daysUntil == 0);
        result.put("isPast", daysUntil < 0);
        result.put("isFuture", daysUntil > 0);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "anniversary", result
        ));
    }
    
    /**
     * 创建新纪念日
     * @param createRequest 创建请求
     * @param request HTTP请求
     * @return 创建结果
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createAnniversary(
            @RequestBody CreateAnniversaryRequest createRequest,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Anniversary anniversary = new Anniversary();
        anniversary.setTitle(createRequest.getTitle());
        anniversary.setDescription(createRequest.getDescription());
        anniversary.setDate(LocalDate.parse(createRequest.getDate()));
        anniversary.setCoreAnniversary(createRequest.isCoreAnniversary());
        anniversary.setReminderDays(createRequest.getReminderDays());
        anniversary.setImageUrl(createRequest.getImageUrl());
        anniversary.setCreatedAt(LocalDateTime.now());
        
        Anniversary savedAnniversary = anniversaryRepository.save(anniversary);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "纪念日创建成功",
            "anniversary", convertToMap(savedAnniversary)
        ));
    }
    
    /**
     * 更新纪念日
     * @param id 纪念日ID
     * @param updateRequest 更新请求
     * @param request HTTP请求
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateAnniversary(
            @PathVariable Long id,
            @RequestBody UpdateAnniversaryRequest updateRequest,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Optional<Anniversary> anniversaryOpt = anniversaryRepository.findById(id);
        if (anniversaryOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Anniversary anniversary = anniversaryOpt.get();
        
        // 更新字段
        if (updateRequest.getTitle() != null) {
            anniversary.setTitle(updateRequest.getTitle());
        }
        if (updateRequest.getDescription() != null) {
            anniversary.setDescription(updateRequest.getDescription());
        }
        if (updateRequest.getDate() != null) {
            anniversary.setDate(LocalDate.parse(updateRequest.getDate()));
        }
        if (updateRequest.getCoreAnniversary() != null) {
            anniversary.setCoreAnniversary(updateRequest.getCoreAnniversary());
        }
        if (updateRequest.getReminderDays() != null) {
            anniversary.setReminderDays(updateRequest.getReminderDays());
        }
        if (updateRequest.getImageUrl() != null) {
            anniversary.setImageUrl(updateRequest.getImageUrl());
        }
        
        Anniversary savedAnniversary = anniversaryRepository.save(anniversary);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "纪念日更新成功",
            "anniversary", convertToMap(savedAnniversary)
        ));
    }
    
    /**
     * 删除纪念日
     * @param id 纪念日ID
     * @param request HTTP请求
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteAnniversary(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Optional<Anniversary> anniversaryOpt = anniversaryRepository.findById(id);
        if (anniversaryOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Anniversary anniversary = anniversaryOpt.get();
        
        // 核心纪念日不允许删除
        if (anniversary.isCoreAnniversary()) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "核心纪念日不允许删除"
            ));
        }
        
        anniversaryRepository.delete(anniversary);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "纪念日删除成功"
        ));
    }
    
    /**
     * 获取纪念日统计信息
     * @return 统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getAnniversaryStats() {
        long totalCount = anniversaryRepository.count();
        long coreCount = anniversaryRepository.countByCoreAnniversaryTrue();
        long customCount = totalCount - coreCount;
        
        LocalDate today = LocalDate.now();
        List<Anniversary> todayAnniversaries = anniversaryRepository.findTodayAnniversaries(today);
        
        LocalDate nextWeek = today.plusDays(7);
        List<Anniversary> upcomingAnniversaries = anniversaryRepository.findUpcomingAnniversaries(today, nextWeek);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "stats", Map.of(
                "totalCount", totalCount,
                "coreCount", coreCount,
                "customCount", customCount,
                "todayCount", todayAnniversaries.size(),
                "upcomingWeekCount", upcomingAnniversaries.size()
            )
        ));
    }
    
    /**
     * 将Anniversary实体转换为Map
     * @param anniversary 纪念日实体
     * @return Map格式的纪念日数据
     */
    private Map<String, Object> convertToMap(Anniversary anniversary) {
        return Map.of(
            "id", anniversary.getId(),
            "title", anniversary.getTitle(),
            "description", anniversary.getDescription() != null ? anniversary.getDescription() : "",
            "date", anniversary.getDate().toString(),
            "coreAnniversary", anniversary.isCoreAnniversary(),
            "reminderDays", anniversary.getReminderDays(),
            "imageUrl", anniversary.getImageUrl() != null ? anniversary.getImageUrl() : "",
            "createdAt", anniversary.getCreatedAt()
        );
    }
    
    // 内部类定义请求体结构
    public static class CreateAnniversaryRequest {
        private String title;
        private String description;
        private String date;
        private boolean coreAnniversary;
        private Integer reminderDays;
        private String imageUrl;
        
        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public boolean isCoreAnniversary() { return coreAnniversary; }
        public void setCoreAnniversary(boolean coreAnniversary) { this.coreAnniversary = coreAnniversary; }
        public Integer getReminderDays() { return reminderDays; }
        public void setReminderDays(Integer reminderDays) { this.reminderDays = reminderDays; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    }
    
    public static class UpdateAnniversaryRequest {
        private String title;
        private String description;
        private String date;
        private Boolean coreAnniversary;
        private Integer reminderDays;
        private String imageUrl;
        
        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public Boolean getCoreAnniversary() { return coreAnniversary; }
        public void setCoreAnniversary(Boolean coreAnniversary) { this.coreAnniversary = coreAnniversary; }
        public Integer getReminderDays() { return reminderDays; }
        public void setReminderDays(Integer reminderDays) { this.reminderDays = reminderDays; }
        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    }
}