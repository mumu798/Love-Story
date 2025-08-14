package com.couple.website.service;

import com.couple.website.entity.User;
import com.couple.website.repository.UserRepository;
import com.couple.website.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录结果
     */
    public Map<String, Object> login(String username, String password) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Optional<User> userOptional = userRepository.findByUsername(username);
            
            if (userOptional.isEmpty()) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }
            
            User user = userOptional.get();
            
            if (!passwordEncoder.matches(password, user.getPasswordHash())) {
                result.put("success", false);
                result.put("message", "密码错误");
                return result;
            }
            
            // 生成JWT令牌
            String token = jwtUtil.generateToken(user.getUsername(), user.getRole().toString(), user.getId());
            
            result.put("success", true);
            result.put("message", "登录成功");
            result.put("token", token);
            result.put("user", getUserInfo(user));
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "登录失败：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 用户注册（仅限情侣双方）
     * @param username 用户名
     * @param password 密码
     * @param displayName 显示名称
     * @param role 用户角色
     * @return 注册结果
     */
    public Map<String, Object> register(String username, String password, String displayName, User.UserRole role) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 检查用户名是否已存在
            if (userRepository.existsByUsername(username)) {
                result.put("success", false);
                result.put("message", "用户名已存在");
                return result;
            }
            
            // 检查是否已有两个用户（情侣限制）
            long userCount = userRepository.count();
            if (userCount >= 2) {
                result.put("success", false);
                result.put("message", "情侣网站仅支持两个用户");
                return result;
            }
            
            // 检查角色是否已被占用
            if (role != User.UserRole.USER && userRepository.findByRole(role).isPresent()) {
                result.put("success", false);
                result.put("message", "该角色已被占用");
                return result;
            }
            
            // 创建新用户
            User user = new User();
            user.setUsername(username);
            user.setPasswordHash(passwordEncoder.encode(password));
            user.setDisplayName(displayName);
            user.setRole(role);
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            
            user = userRepository.save(user);
            
            // 生成JWT令牌
            String token = jwtUtil.generateToken(user.getUsername(), user.getRole().toString(), user.getId());
            
            result.put("success", true);
            result.put("message", "注册成功");
            result.put("token", token);
            result.put("user", getUserInfo(user));
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "注册失败：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 验证JWT令牌
     * @param token JWT令牌
     * @return 验证结果
     */
    public Map<String, Object> validateToken(String token) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            if (!jwtUtil.isValidTokenFormat(token)) {
                result.put("valid", false);
                result.put("message", "令牌格式无效");
                return result;
            }
            
            String username = jwtUtil.getUsernameFromToken(token);
            Optional<User> userOptional = userRepository.findByUsername(username);
            
            if (userOptional.isEmpty()) {
                result.put("valid", false);
                result.put("message", "用户不存在");
                return result;
            }
            
            User user = userOptional.get();
            
            if (jwtUtil.validateToken(token, username)) {
                result.put("valid", true);
                result.put("user", getUserInfo(user));
            } else {
                result.put("valid", false);
                result.put("message", "令牌已过期或无效");
            }
            
        } catch (Exception e) {
            result.put("valid", false);
            result.put("message", "令牌验证失败：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 刷新JWT令牌
     * @param token 原JWT令牌
     * @return 刷新结果
     */
    public Map<String, Object> refreshToken(String token) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            String username = jwtUtil.getUsernameFromToken(token);
            Optional<User> userOptional = userRepository.findByUsername(username);
            
            if (userOptional.isEmpty()) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }
            
            User user = userOptional.get();
            String newToken = jwtUtil.generateToken(user.getUsername(), user.getRole().toString(), user.getId());
            
            result.put("success", true);
            result.put("token", newToken);
            result.put("user", getUserInfo(user));
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "令牌刷新失败：" + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 根据用户名获取用户
     * @param username 用户名
     * @return 用户信息
     */
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    /**
     * 根据用户ID获取用户
     * @param userId 用户ID
     * @return 用户信息
     */
    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }
    
    /**
     * 获取用户信息（不包含敏感信息）
     * @param user 用户实体
     * @return 用户信息Map
     */
    private Map<String, Object> getUserInfo(User user) {
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("displayName", user.getDisplayName());
        userInfo.put("role", user.getRole().toString());
        userInfo.put("createdAt", user.getCreatedAt());
        return userInfo;
    }
    
    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改结果
     */
    public Map<String, Object> changePassword(Long userId, String oldPassword, String newPassword) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Optional<User> userOptional = userRepository.findById(userId);
            
            if (userOptional.isEmpty()) {
                result.put("success", false);
                result.put("message", "用户不存在");
                return result;
            }
            
            User user = userOptional.get();
            
            if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
                result.put("success", false);
                result.put("message", "原密码错误");
                return result;
            }
            
            user.setPasswordHash(passwordEncoder.encode(newPassword));
            user.setUpdatedAt(LocalDateTime.now());
            userRepository.save(user);
            
            result.put("success", true);
            result.put("message", "密码修改成功");
            
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "密码修改失败：" + e.getMessage());
        }
        
        return result;
    }
}