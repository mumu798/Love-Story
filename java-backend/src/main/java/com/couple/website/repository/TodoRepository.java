package com.couple.website.repository;

import com.couple.website.entity.Todo;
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
public interface TodoRepository extends JpaRepository<Todo, Long> {
    
    /**
     * 根据用户和类型查询待办事项
     * @param user 用户
     * @param type 类型
     * @param pageable 分页参数
     * @return 待办事项分页结果
     */
    Page<Todo> findByUserAndTypeOrderByCreatedAtDesc(User user, Todo.TodoType type, Pageable pageable);
    
    /**
     * 根据用户和状态查询待办事项
     * @param user 用户
     * @param status 状态
     * @param pageable 分页参数
     * @return 待办事项分页结果
     */
    Page<Todo> findByUserAndStatusOrderByCreatedAtDesc(User user, Todo.Status status, Pageable pageable);
    
    /**
     * 根据用户和优先级查询待办事项
     * @param user 用户
     * @param priority 优先级
     * @param pageable 分页参数
     * @return 待办事项分页结果
     */
    Page<Todo> findByUserAndPriorityOrderByCreatedAtDesc(User user, Todo.Priority priority, Pageable pageable);
    
    /**
     * 根据用户查询所有待办事项
     * @param user 用户
     * @param pageable 分页参数
     * @return 待办事项分页结果
     */
    Page<Todo> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    /**
     * 根据类型查询待办事项
     * @param type 类型
     * @param pageable 分页参数
     * @return 待办事项分页结果
     */
    Page<Todo> findByTypeOrderByCreatedAtDesc(Todo.TodoType type, Pageable pageable);
    
    /**
     * 根据状态查询待办事项
     * @param status 状态
     * @param pageable 分页参数
     * @return 待办事项分页结果
     */
    Page<Todo> findByStatusOrderByCreatedAtDesc(Todo.Status status, Pageable pageable);
    
    /**
     * 获取用户的待完成事项
     * @param user 用户
     * @return 待完成事项列表
     */
    @Query("SELECT t FROM Todo t WHERE t.user = :user AND t.status IN ('PENDING', 'IN_PROGRESS') ORDER BY t.priority DESC, t.createdAt ASC")
    List<Todo> findPendingTodosByUser(@Param("user") User user);
    
    /**
     * 获取用户的高优先级待办事项
     * @param user 用户
     * @return 高优先级待办事项列表
     */
    @Query("SELECT t FROM Todo t WHERE t.user = :user AND t.priority = 'HIGH' AND t.status IN ('PENDING', 'IN_PROGRESS') ORDER BY t.createdAt ASC")
    List<Todo> findHighPriorityTodosByUser(@Param("user") User user);
    
    /**
     * 获取即将到期的待办事项
     * @param user 用户
     * @param dueDate 到期时间
     * @return 即将到期的待办事项列表
     */
    @Query("SELECT t FROM Todo t WHERE t.user = :user AND t.dueDate <= :dueDate AND t.status IN ('PENDING', 'IN_PROGRESS') ORDER BY t.dueDate ASC")
    List<Todo> findUpcomingTodosByUser(@Param("user") User user, @Param("dueDate") LocalDateTime dueDate);
    
    /**
     * 根据标题关键词搜索待办事项
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 待办事项分页结果
     */
    @Query("SELECT t FROM Todo t WHERE t.title LIKE %:keyword% ORDER BY t.createdAt DESC")
    Page<Todo> findByTitleContainingIgnoreCase(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 根据用户获取统计信息
     * @param user 用户
     * @param status 状态
     * @return 该状态的待办事项数量
     */
    long countByUserAndStatus(User user, Todo.Status status);
    
    /**
     * 根据用户和类型获取统计信息
     * @param user 用户
     * @param type 类型
     * @return 该类型的待办事项数量
     */
    long countByUserAndType(User user, Todo.TodoType type);
    
    /**
     * 获取用户最近完成的待办事项
     * @param user 用户
     * @param limit 限制数量
     * @return 最近完成的待办事项列表
     */
    @Query("SELECT t FROM Todo t WHERE t.user = :user AND t.status = 'COMPLETED' ORDER BY t.completedAt DESC LIMIT :limit")
    List<Todo> findRecentCompletedTodosByUser(@Param("user") User user, @Param("limit") int limit);
    
    /**
     * 获取所有待办事项按创建时间倒序
     * @param pageable 分页参数
     * @return 待办事项分页结果
     */
    Page<Todo> findAllByOrderByCreatedAtDesc(Pageable pageable);
}