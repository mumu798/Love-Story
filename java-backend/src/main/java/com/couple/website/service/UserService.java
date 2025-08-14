package com.couple.website.service;

import com.couple.website.entity.User;
import com.couple.website.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * 获取所有用户
     * @return 用户列表
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * 根据ID获取用户
     * @param id 用户ID
     * @return 用户信息
     */
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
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
     * 根据角色获取用户
     * @param role 用户角色
     * @return 用户信息
     */
    public Optional<User> getUserByRole(User.Role role) {
        return userRepository.findByRole(role);
    }
    
    /**
     * 根据显示名称获取用户
     * @param displayName 显示名称
     * @return 用户信息
     */
    public Optional<User> getUserByDisplayName(String displayName) {
        return userRepository.findByDisplayName(displayName);
    }
    
    /**
     * 检查用户名是否存在
     * @param username 用户名
     * @return 是否存在
     */
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    /**
     * 获取用户总数
     * @return 用户总数
     */
    public long getUserCount() {
        return userRepository.count();
    }
    
    /**
     * 创建新用户
     * @param username 用户名
     * @param password 密码
     * @param displayName 显示名称
     * @param role 角色
     * @return 创建的用户
     */
    public User createUser(String username, String password, String displayName, User.Role role) {
        // 检查用户名是否已存在
        if (existsByUsername(username)) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查角色是否已被占用
        if (getUserByRole(role).isPresent()) {
            throw new RuntimeException("该角色已被占用");
        }
        
        // 检查用户总数是否超过限制（情侣网站只允许2个用户）
        if (getUserCount() >= 2) {
            throw new RuntimeException("用户数量已达上限");
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setDisplayName(displayName);
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(user);
    }
    
    /**
     * 更新用户显示名称
     * @param userId 用户ID
     * @param displayName 新的显示名称
     * @return 更新后的用户
     */
    public User updateDisplayName(Long userId, String displayName) {
        User user = getUserById(userId)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setDisplayName(displayName);
        user.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(user);
    }
    
    /**
     * 更新用户密码
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 更新后的用户
     */
    public User updatePassword(Long userId, String newPassword) {
        User user = getUserById(userId)
            .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        
        return userRepository.save(user);
    }
    
    /**
     * 验证用户密码
     * @param user 用户
     * @param rawPassword 原始密码
     * @return 是否匹配
     */
    public boolean checkPassword(User user, String rawPassword) {
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }
    
    /**
     * 获取对方用户信息
     * @param currentUserId 当前用户ID
     * @return 对方用户信息
     */
    public Optional<User> getPartnerUser(Long currentUserId) {
        List<User> allUsers = getAllUsers();
        return allUsers.stream()
            .filter(user -> !user.getId().equals(currentUserId))
            .findFirst();
    }
    
    /**
     * 获取用户统计信息
     * @return 统计信息
     */
    public UserStats getUserStats() {
        long totalUsers = getUserCount();
        long boyfriendCount = userRepository.findByRole(User.Role.BOYFRIEND).isPresent() ? 1 : 0;
        long girlfriendCount = userRepository.findByRole(User.Role.GIRLFRIEND).isPresent() ? 1 : 0;
        
        return new UserStats(totalUsers, boyfriendCount, girlfriendCount);
    }
    
    /**
     * 用户统计信息类
     */
    public static class UserStats {
        private final long totalUsers;
        private final long boyfriendCount;
        private final long girlfriendCount;
        
        public UserStats(long totalUsers, long boyfriendCount, long girlfriendCount) {
            this.totalUsers = totalUsers;
            this.boyfriendCount = boyfriendCount;
            this.girlfriendCount = girlfriendCount;
        }
        
        public long getTotalUsers() { return totalUsers; }
        public long getBoyfriendCount() { return boyfriendCount; }
        public long getGirlfriendCount() { return girlfriendCount; }
    }
}