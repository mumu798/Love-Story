package com.couple.website.repository;

import com.couple.website.entity.Interaction;
import com.couple.website.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InteractionRepository extends JpaRepository<Interaction, Long> {
    
    /**
     * 根据用户和互动类型查询
     * @param user 用户
     * @param type 互动类型
     * @param pageable 分页参数
     * @return 互动记录分页结果
     */
    Page<Interaction> findByUserAndTypeOrderByCreatedAtDesc(User user, Interaction.InteractionType type, Pageable pageable);
    
    /**
     * 根据用户查询所有互动记录
     * @param user 用户
     * @param pageable 分页参数
     * @return 互动记录分页结果
     */
    Page<Interaction> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    /**
     * 根据互动类型查询
     * @param type 互动类型
     * @param pageable 分页参数
     * @return 互动记录分页结果
     */
    Page<Interaction> findByTypeOrderByCreatedAtDesc(Interaction.InteractionType type, Pageable pageable);
    
    /**
     * 检查用户今日是否已签到
     * @param user 用户
     * @param startOfDay 今日开始时间
     * @param endOfDay 今日结束时间
     * @return 今日签到记录
     */
    @Query("SELECT i FROM Interaction i WHERE i.user = :user AND i.type = 'DAILY_CHECKIN' AND i.createdAt BETWEEN :startOfDay AND :endOfDay")
    Optional<Interaction> findTodayCheckinByUser(@Param("user") User user, 
                                                  @Param("startOfDay") LocalDateTime startOfDay, 
                                                  @Param("endOfDay") LocalDateTime endOfDay);
    
    /**
     * 获取用户总积分
     * @param user 用户
     * @return 用户总积分
     */
    @Query("SELECT COALESCE(SUM(i.points), 0) FROM Interaction i WHERE i.user = :user")
    Integer getTotalPointsByUser(@Param("user") User user);
    
    /**
     * 获取用户连续签到天数
     * @param user 用户
     * @return 连续签到天数
     */
    @Query(value = "SELECT COUNT(*) FROM (" +
           "SELECT DATE(created_at) as check_date " +
           "FROM interactions " +
           "WHERE user_id = :userId AND type = 'DAILY_CHECKIN' " +
           "AND DATE(created_at) >= DATE('now', '-30 days') " +
           "GROUP BY DATE(created_at) " +
           "ORDER BY check_date DESC" +
           ") as consecutive_days", nativeQuery = true)
    Integer getConsecutiveCheckinDays(@Param("userId") Long userId);
    
    /**
     * 获取用户最近的互动记录
     * @param user 用户
     * @param limit 限制数量
     * @return 最近的互动记录列表
     */
    @Query("SELECT i FROM Interaction i WHERE i.user = :user ORDER BY i.createdAt DESC LIMIT :limit")
    List<Interaction> findRecentInteractionsByUser(@Param("user") User user, @Param("limit") int limit);
    
    /**
     * 根据时间范围查询互动记录
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param pageable 分页参数
     * @return 互动记录分页结果
     */
    @Query("SELECT i FROM Interaction i WHERE i.createdAt BETWEEN :startDate AND :endDate ORDER BY i.createdAt DESC")
    Page<Interaction> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                             @Param("endDate") LocalDateTime endDate, 
                                             Pageable pageable);
    
    /**
     * 获取用户指定类型的互动记录数量
     * @param user 用户
     * @param type 互动类型
     * @return 互动记录数量
     */
    long countByUserAndType(User user, Interaction.InteractionType type);
    
    /**
     * 获取用户本月签到次数
     * @param user 用户
     * @param startOfMonth 本月开始时间
     * @param endOfMonth 本月结束时间
     * @return 本月签到次数
     */
    @Query("SELECT COUNT(i) FROM Interaction i WHERE i.user = :user AND i.type = 'DAILY_CHECKIN' AND i.createdAt BETWEEN :startOfMonth AND :endOfMonth")
    long getMonthlyCheckinCount(@Param("user") User user, 
                                @Param("startOfMonth") LocalDateTime startOfMonth, 
                                @Param("endOfMonth") LocalDateTime endOfMonth);
    
    /**
     * 获取随机提问记录
     * @param limit 限制数量
     * @return 随机提问记录列表
     */
    @Query("SELECT i FROM Interaction i WHERE i.type = 'RANDOM_QUESTION' ORDER BY RANDOM() LIMIT :limit")
    List<Interaction> findRandomQuestions(@Param("limit") int limit);
    
    /**
     * 获取所有互动记录按创建时间倒序
     * @param pageable 分页参数
     * @return 互动记录分页结果
     */
    Page<Interaction> findAllByOrderByCreatedAtDesc(Pageable pageable);
}