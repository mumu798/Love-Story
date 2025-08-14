package com.couple.website.repository;

import com.couple.website.entity.Diary;
import com.couple.website.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DiaryRepository extends JpaRepository<Diary, Long> {
    
    /**
     * 根据用户ID分页查询日记
     * @param user 用户
     * @param pageable 分页参数
     * @return 日记分页结果
     */
    Page<Diary> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    /**
     * 根据心情标签查询日记
     * @param mood 心情标签
     * @param pageable 分页参数
     * @return 日记分页结果
     */
    Page<Diary> findByMoodOrderByCreatedAtDesc(String mood, Pageable pageable);
    
    /**
     * 根据用户和心情查询日记
     * @param user 用户
     * @param mood 心情标签
     * @param pageable 分页参数
     * @return 日记分页结果
     */
    Page<Diary> findByUserAndMoodOrderByCreatedAtDesc(User user, String mood, Pageable pageable);
    
    /**
     * 根据标题关键词搜索日记
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 日记分页结果
     */
    @Query("SELECT d FROM Diary d WHERE d.title LIKE %:keyword% ORDER BY d.createdAt DESC")
    Page<Diary> findByTitleContainingIgnoreCase(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 根据内容关键词搜索日记
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 日记分页结果
     */
    @Query("SELECT d FROM Diary d WHERE d.content LIKE %:keyword% ORDER BY d.createdAt DESC")
    Page<Diary> findByContentContainingIgnoreCase(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 获取用户最近的日记
     * @param user 用户
     * @param limit 限制数量
     * @return 最近的日记列表
     */
    @Query("SELECT d FROM Diary d WHERE d.user = :user ORDER BY d.createdAt DESC LIMIT :limit")
    List<Diary> findRecentDiariesByUser(@Param("user") User user, @Param("limit") int limit);
    
    /**
     * 根据时间范围查询日记
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param pageable 分页参数
     * @return 日记分页结果
     */
    @Query("SELECT d FROM Diary d WHERE d.createdAt BETWEEN :startDate AND :endDate ORDER BY d.createdAt DESC")
    Page<Diary> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                       @Param("endDate") LocalDateTime endDate, 
                                       Pageable pageable);
    
    /**
     * 获取用户日记总数
     * @param user 用户
     * @return 日记总数
     */
    long countByUser(User user);
    
    /**
     * 获取所有日记按创建时间倒序
     * @param pageable 分页参数
     * @return 日记分页结果
     */
    Page<Diary> findAllByOrderByCreatedAtDesc(Pageable pageable);
}