package com.couple.website.repository;

import com.couple.website.entity.Photo;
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
public interface PhotoRepository extends JpaRepository<Photo, Long> {
    
    /**
     * 根据用户分页查询照片
     * @param user 用户
     * @param pageable 分页参数
     * @return 照片分页结果
     */
    Page<Photo> findByUserOrderByUploadedAtDesc(User user, Pageable pageable);
    
    /**
     * 根据分类查询照片
     * @param category 分类
     * @param pageable 分页参数
     * @return 照片分页结果
     */
    Page<Photo> findByCategoryOrderByUploadedAtDesc(String category, Pageable pageable);
    
    /**
     * 根据用户和分类查询照片
     * @param user 用户
     * @param category 分类
     * @param pageable 分页参数
     * @return 照片分页结果
     */
    Page<Photo> findByUserAndCategoryOrderByUploadedAtDesc(User user, String category, Pageable pageable);
    
    /**
     * 获取所有分类
     * @return 分类列表
     */
    @Query("SELECT DISTINCT p.category FROM Photo p ORDER BY p.category ASC")
    List<String> findAllCategories();
    
    /**
     * 根据用户获取所有分类
     * @param user 用户
     * @return 用户的分类列表
     */
    @Query("SELECT DISTINCT p.category FROM Photo p WHERE p.user = :user ORDER BY p.category ASC")
    List<String> findCategoriesByUser(@Param("user") User user);
    
    /**
     * 根据文件名查询照片
     * @param filename 文件名
     * @return 照片信息
     */
    Photo findByFilename(String filename);
    
    /**
     * 根据时间范围查询照片
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param pageable 分页参数
     * @return 照片分页结果
     */
    @Query("SELECT p FROM Photo p WHERE p.uploadedAt BETWEEN :startDate AND :endDate ORDER BY p.uploadedAt DESC")
    Page<Photo> findByUploadedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                        @Param("endDate") LocalDateTime endDate, 
                                        Pageable pageable);
    
    /**
     * 根据拍摄时间范围查询照片
     * @param startDate 开始时间
     * @param endDate 结束时间
     * @param pageable 分页参数
     * @return 照片分页结果
     */
    @Query("SELECT p FROM Photo p WHERE p.takenAt BETWEEN :startDate AND :endDate ORDER BY p.takenAt DESC")
    Page<Photo> findByTakenAtBetween(@Param("startDate") LocalDateTime startDate, 
                                     @Param("endDate") LocalDateTime endDate, 
                                     Pageable pageable);
    
    /**
     * 获取最近上传的照片
     * @param limit 限制数量
     * @return 最近上传的照片列表
     */
    @Query("SELECT p FROM Photo p ORDER BY p.uploadedAt DESC LIMIT :limit")
    List<Photo> findRecentPhotos(@Param("limit") int limit);
    
    /**
     * 根据用户获取最近上传的照片
     * @param user 用户
     * @param limit 限制数量
     * @return 用户最近上传的照片列表
     */
    @Query("SELECT p FROM Photo p WHERE p.user = :user ORDER BY p.uploadedAt DESC LIMIT :limit")
    List<Photo> findRecentPhotosByUser(@Param("user") User user, @Param("limit") int limit);
    
    /**
     * 根据描述关键词搜索照片
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 照片分页结果
     */
    @Query("SELECT p FROM Photo p WHERE p.description LIKE %:keyword% ORDER BY p.uploadedAt DESC")
    Page<Photo> findByDescriptionContainingIgnoreCase(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 获取用户照片总数
     * @param user 用户
     * @return 照片总数
     */
    long countByUser(User user);
    
    /**
     * 根据分类获取照片数量
     * @param category 分类
     * @return 该分类的照片数量
     */
    long countByCategory(String category);
    
    /**
     * 获取所有照片按上传时间倒序
     * @param pageable 分页参数
     * @return 照片分页结果
     */
    Page<Photo> findAllByOrderByUploadedAtDesc(Pageable pageable);
}