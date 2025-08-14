package com.couple.website.controller;

import com.couple.website.entity.User;
import com.couple.website.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * 获取所有用户信息（情侣双方）
     * @return 用户列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllUsers() {
        List<User> users = userRepository.findAll();
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "users", users.stream().map(user -> Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "displayName", user.getDisplayName(),
                "role", user.getRole().toString(),
                "createdAt", user.getCreatedAt()
            )).toList()
        ));
    }
    
    /**
     * 根据ID获取用户信息
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getUserById(@PathVariable Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        User user = userOpt.get();
        return ResponseEntity.ok(Map.of(
            "success", true,
            "user", Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "displayName", user.getDisplayName(),
                "role", user.getRole().toString(),
                "createdAt", user.getCreatedAt(),
                "updatedAt", user.getUpdatedAt()
            )
        ));
    }
    
    /**
     * 根据角色获取用户信息
     * @param role 用户角色（HIM/HER）
     * @return 用户信息
     */
    @GetMapping("/role/{role}")
    public ResponseEntity<Map<String, Object>> getUserByRole(@PathVariable String role) {
        try {
            User.UserRole userRole = User.UserRole.valueOf(role.toUpperCase());
            Optional<User> userOpt = userRepository.findByRole(userRole);
            
            if (userOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            User user = userOpt.get();
            return ResponseEntity.ok(Map.of(
                "success", true,
                "user", Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "displayName", user.getDisplayName(),
                    "role", user.getRole().toString(),
                    "createdAt", user.getCreatedAt()
                )
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "无效的用户角色"
            ));
        }
    }
    
    /**
     * 更新用户显示名称
     * @param updateRequest 更新请求
     * @param request HTTP请求
     * @return 更新结果
     */
    @PutMapping("/display-name")
    public ResponseEntity<Map<String, Object>> updateDisplayName(
            @RequestBody UpdateDisplayNameRequest updateRequest,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        User user = userOpt.get();
        user.setDisplayName(updateRequest.getDisplayName());
        userRepository.save(user);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "显示名称更新成功",
            "user", Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "displayName", user.getDisplayName(),
                "role", user.getRole().toString()
            )
        ));
    }
    
    /**
     * 获取用户统计信息
     * @return 统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getUserStats() {
        long totalUsers = userRepository.count();
        boolean himExists = userRepository.findByRole(User.UserRole.HIM).isPresent();
        boolean herExists = userRepository.findByRole(User.UserRole.HER).isPresent();
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "stats", Map.of(
                "totalUsers", totalUsers,
                "himExists", himExists,
                "herExists", herExists,
                "isComplete", himExists && herExists
            )
        ));
    }
    
    /**
     * 获取对方用户信息
     * @param request HTTP请求
     * @return 对方用户信息
     */
    @GetMapping("/partner")
    public ResponseEntity<Map<String, Object>> getPartner(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Optional<User> currentUserOpt = userRepository.findById(userId);
        if (currentUserOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        User currentUser = currentUserOpt.get();
        User.UserRole partnerRole = currentUser.getRole() == User.UserRole.HIM ? 
            User.UserRole.HER : User.UserRole.HIM;
        
        Optional<User> partnerOpt = userRepository.findByRole(partnerRole);
        if (partnerOpt.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                "success", true,
                "partner", null,
                "message", "对方尚未注册"
            ));
        }
        
        User partner = partnerOpt.get();
        return ResponseEntity.ok(Map.of(
            "success", true,
            "partner", Map.of(
                "id", partner.getId(),
                "username", partner.getUsername(),
                "displayName", partner.getDisplayName(),
                "role", partner.getRole().toString(),
                "createdAt", partner.getCreatedAt()
            )
        ));
    }
    
    // 内部类定义请求体结构
    public static class UpdateDisplayNameRequest {
        private String displayName;
        
        // Getters and Setters
        public String getDisplayName() { return displayName; }
        public void setDisplayName(String displayName) { this.displayName = displayName; }
    }
}