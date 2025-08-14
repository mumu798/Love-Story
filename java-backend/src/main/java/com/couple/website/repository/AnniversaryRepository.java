package com.couple.website.repository;

import com.couple.website.entity.Anniversary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AnniversaryRepository extends JpaRepository<Anniversary, Long> {
    
    /**
     * 获取所有核心纪念日
     * @return 核心纪念日列表
     */
    List<Anniversary> findByIsCoreTrue();
    
    /**
     * 获取所有自定义纪念日
     * @return 自定义纪念日列表
     */
    List<Anniversary> findByIsCoreFalse();
    
    /**
     * 根据纪念日日期查询
     * @param date 纪念日日期
     * @return 纪念日列表
     */
    List<Anniversary> findByAnniversaryDate(LocalDate date);
    
    /**
     * 查询指定日期范围内的纪念日
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 纪念日列表
     */
    @Query("SELECT a FROM Anniversary a WHERE a.anniversaryDate BETWEEN :startDate AND :endDate ORDER BY a.anniversaryDate ASC")
    List<Anniversary> findByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    /**
     * 获取即将到来的纪念日（根据提醒天数）
     * @param currentDate 当前日期
     * @param reminderDays 提醒天数
     * @return 即将到来的纪念日列表
     */
    @Query("SELECT a FROM Anniversary a WHERE " +
           "(a.anniversaryDate >= :currentDate AND a.anniversaryDate <= DATE_ADD(:currentDate, INTERVAL a.reminderDays DAY)) " +
           "OR (MONTH(a.anniversaryDate) = MONTH(:currentDate) AND DAY(a.anniversaryDate) = DAY(:currentDate)) " +
           "ORDER BY a.anniversaryDate ASC")
    List<Anniversary> findUpcomingAnniversaries(@Param("currentDate") LocalDate currentDate, @Param("reminderDays") int reminderDays);
    
    /**
     * 根据标题搜索纪念日
     * @param keyword 关键词
     * @return 纪念日列表
     */
    @Query("SELECT a FROM Anniversary a WHERE a.title LIKE %:keyword% ORDER BY a.anniversaryDate DESC")
    List<Anniversary> findByTitleContainingIgnoreCase(@Param("keyword") String keyword);
    
    /**
     * 获取今天的纪念日
     * @param today 今天日期
     * @return 今天的纪念日列表
     */
    @Query("SELECT a FROM Anniversary a WHERE MONTH(a.anniversaryDate) = MONTH(:today) AND DAY(a.anniversaryDate) = DAY(:today)")
    List<Anniversary> findTodayAnniversaries(@Param("today") LocalDate today);
    
    /**
     * 获取本月的纪念日
     * @param month 月份
     * @param year 年份
     * @return 本月的纪念日列表
     */
    @Query("SELECT a FROM Anniversary a WHERE MONTH(a.anniversaryDate) = :month AND (YEAR(a.anniversaryDate) = :year OR a.isCore = true) ORDER BY DAY(a.anniversaryDate) ASC")
    List<Anniversary> findByMonth(@Param("month") int month, @Param("year") int year);
    
    /**
     * 获取所有纪念日按日期排序
     * @return 所有纪念日列表
     */
    List<Anniversary> findAllByOrderByAnniversaryDateAsc();
    
    /**
     * 获取核心纪念日数量
     * @return 核心纪念日数量
     */
    long countByIsCoreTrue();
}