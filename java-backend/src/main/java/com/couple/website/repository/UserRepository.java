package com.couple.website.repository;

import com.couple.website.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * 根据用户名查找用户
     * @param username 用户名
     * @return 用户信息
     */
    Optional<User> findByUsername(String username);
    
    /**
     * 根据用户角色查找用户
     * @param role 用户角色
     * @return 用户信息
     */
    Optional<User> findByRole(User.Role role);
    
    /**
     * 检查用户名是否存在
     * @param username 用户名
     * @return 是否存在
     */
    boolean existsByUsername(String username);
    
    /**
     * 根据显示名称查找用户
     * @param displayName 显示名称
     * @return 用户信息
     */
    Optional<User> findByDisplayName(String displayName);
    
    /**
     * 获取所有用户数量
     * @return 用户总数
     */
    @Query("SELECT COUNT(u) FROM User u")
    long countAllUsers();
    
    /**
     * 根据角色获取用户数量
     * @param role 用户角色
     * @return 该角色的用户数量
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countByRole(@Param("role") User.Role role);
}