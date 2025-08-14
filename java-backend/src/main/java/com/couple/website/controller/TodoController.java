package com.couple.website.controller;

import com.couple.website.entity.Todo;
import com.couple.website.repository.TodoRepository;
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
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/todos")
@CrossOrigin(origins = "*")
public class TodoController {
    
    @Autowired
    private TodoRepository todoRepository;
    
    /**
     * 获取所有待办事项
     * @param page 页码
     * @param size 每页大小
     * @param type 类型筛选
     * @param status 状态筛选
     * @param priority 优先级筛选
     * @return 待办事项列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllTodos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Todo> todoPage;
        
        // 根据筛选条件查询
        if (type != null && status != null && priority != null) {
            todoPage = todoRepository.findByTypeAndStatusAndPriority(
                Todo.TodoType.valueOf(type.toUpperCase()),
                Todo.Status.valueOf(status.toUpperCase()),
                Todo.Priority.valueOf(priority.toUpperCase()),
                pageable
            );
        } else if (type != null && status != null) {
            todoPage = todoRepository.findByTypeAndStatus(
                Todo.TodoType.valueOf(type.toUpperCase()),
                Todo.Status.valueOf(status.toUpperCase()),
                pageable
            );
        } else if (type != null) {
            todoPage = todoRepository.findByType(Todo.TodoType.valueOf(type.toUpperCase()), pageable);
        } else if (status != null) {
            todoPage = todoRepository.findByStatus(Todo.Status.valueOf(status.toUpperCase()), pageable);
        } else if (priority != null) {
            todoPage = todoRepository.findByPriority(Todo.Priority.valueOf(priority.toUpperCase()), pageable);
        } else {
            todoPage = todoRepository.findAll(pageable);
        }
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "todos", todoPage.getContent().stream().map(this::convertToMap).toList(),
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", todoPage.getTotalPages(),
                "totalElements", todoPage.getTotalElements(),
                "size", size
            )
        ));
    }
    
    /**
     * 获取当前用户的待办事项
     * @param page 页码
     * @param size 每页大小
     * @param type 类型筛选
     * @param status 状态筛选
     * @param request HTTP请求
     * @return 用户待办事项列表
     */
    @GetMapping("/my")
    public ResponseEntity<Map<String, Object>> getMyTodos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Todo> todoPage;
        
        if (type != null && status != null) {
            todoPage = todoRepository.findByUserIdAndTypeAndStatus(
                userId,
                Todo.TodoType.valueOf(type.toUpperCase()),
                Todo.Status.valueOf(status.toUpperCase()),
                pageable
            );
        } else if (type != null) {
            todoPage = todoRepository.findByUserIdAndType(userId, Todo.TodoType.valueOf(type.toUpperCase()), pageable);
        } else if (status != null) {
            todoPage = todoRepository.findByUserIdAndStatus(userId, Todo.Status.valueOf(status.toUpperCase()), pageable);
        } else {
            todoPage = todoRepository.findByUserId(userId, pageable);
        }
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "todos", todoPage.getContent().stream().map(this::convertToMap).toList(),
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", todoPage.getTotalPages(),
                "totalElements", todoPage.getTotalElements(),
                "size", size
            )
        ));
    }
    
    /**
     * 获取待完成的待办事项
     * @param request HTTP请求
     * @return 待完成的待办事项列表
     */
    @GetMapping("/pending")
    public ResponseEntity<Map<String, Object>> getPendingTodos(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        List<Todo> todos = todoRepository.findPendingTodosByUserId(userId);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "todos", todos.stream().map(this::convertToMap).toList()
        ));
    }
    
    /**
     * 获取高优先级待办事项
     * @param request HTTP请求
     * @return 高优先级待办事项列表
     */
    @GetMapping("/high-priority")
    public ResponseEntity<Map<String, Object>> getHighPriorityTodos(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        List<Todo> todos = todoRepository.findHighPriorityTodosByUserId(userId);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "todos", todos.stream().map(this::convertToMap).toList()
        ));
    }
    
    /**
     * 获取即将到期的待办事项
     * @param days 未来天数
     * @param request HTTP请求
     * @return 即将到期的待办事项列表
     */
    @GetMapping("/due-soon")
    public ResponseEntity<Map<String, Object>> getDueSoonTodos(
            @RequestParam(defaultValue = "7") int days,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        LocalDate endDate = LocalDate.now().plusDays(days);
        List<Todo> todos = todoRepository.findDueSoonTodosByUserId(userId, endDate);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "todos", todos.stream().map(this::convertToMap).toList(),
            "days", days
        ));
    }
    
    /**
     * 搜索待办事项
     * @param keyword 关键词
     * @param page 页码
     * @param size 每页大小
     * @param request HTTP请求
     * @return 搜索结果
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchTodos(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Todo> todoPage = todoRepository.findByUserIdAndTitleContaining(userId, keyword, pageable);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "todos", todoPage.getContent().stream().map(this::convertToMap).toList(),
            "keyword", keyword,
            "pagination", Map.of(
                "currentPage", page,
                "totalPages", todoPage.getTotalPages(),
                "totalElements", todoPage.getTotalElements(),
                "size", size
            )
        ));
    }
    
    /**
     * 根据ID获取待办事项详情
     * @param id 待办事项ID
     * @return 待办事项详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getTodoById(@PathVariable Long id) {
        Optional<Todo> todoOpt = todoRepository.findById(id);
        
        if (todoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Todo todo = todoOpt.get();
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "todo", convertToMap(todo)
        ));
    }
    
    /**
     * 创建新待办事项
     * @param createRequest 创建请求
     * @param request HTTP请求
     * @return 创建结果
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createTodo(
            @RequestBody CreateTodoRequest createRequest,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Todo todo = new Todo();
        todo.setUserId(userId);
        todo.setTitle(createRequest.getTitle());
        todo.setDescription(createRequest.getDescription());
        todo.setType(Todo.TodoType.valueOf(createRequest.getType().toUpperCase()));
        todo.setPriority(Todo.Priority.valueOf(createRequest.getPriority().toUpperCase()));
        todo.setStatus(Todo.Status.PENDING);
        
        // 解析截止日期
        if (createRequest.getDueDate() != null && !createRequest.getDueDate().trim().isEmpty()) {
            try {
                todo.setDueDate(LocalDate.parse(createRequest.getDueDate()));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "截止日期格式错误"
                ));
            }
        }
        
        todo.setCreatedAt(LocalDateTime.now());
        todo.setUpdatedAt(LocalDateTime.now());
        
        Todo savedTodo = todoRepository.save(todo);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "待办事项创建成功",
            "todo", convertToMap(savedTodo)
        ));
    }
    
    /**
     * 更新待办事项
     * @param id 待办事项ID
     * @param updateRequest 更新请求
     * @param request HTTP请求
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateTodo(
            @PathVariable Long id,
            @RequestBody UpdateTodoRequest updateRequest,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Optional<Todo> todoOpt = todoRepository.findById(id);
        if (todoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Todo todo = todoOpt.get();
        
        // 检查权限（只能修改自己的待办事项）
        if (!todo.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of(
                "success", false,
                "message", "无权限修改此待办事项"
            ));
        }
        
        // 更新字段
        if (updateRequest.getTitle() != null) {
            todo.setTitle(updateRequest.getTitle());
        }
        if (updateRequest.getDescription() != null) {
            todo.setDescription(updateRequest.getDescription());
        }
        if (updateRequest.getType() != null) {
            todo.setType(Todo.TodoType.valueOf(updateRequest.getType().toUpperCase()));
        }
        if (updateRequest.getPriority() != null) {
            todo.setPriority(Todo.Priority.valueOf(updateRequest.getPriority().toUpperCase()));
        }
        if (updateRequest.getStatus() != null) {
            Todo.Status newStatus = Todo.Status.valueOf(updateRequest.getStatus().toUpperCase());
            todo.setStatus(newStatus);
            
            // 如果状态变为完成，设置完成时间
            if (newStatus == Todo.Status.COMPLETED && todo.getCompletedAt() == null) {
                todo.setCompletedAt(LocalDateTime.now());
            } else if (newStatus != Todo.Status.COMPLETED) {
                todo.setCompletedAt(null);
            }
        }
        if (updateRequest.getDueDate() != null) {
            try {
                todo.setDueDate(LocalDate.parse(updateRequest.getDueDate()));
            } catch (Exception e) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", "截止日期格式错误"
                ));
            }
        }
        
        todo.setUpdatedAt(LocalDateTime.now());
        
        Todo savedTodo = todoRepository.save(todo);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "待办事项更新成功",
            "todo", convertToMap(savedTodo)
        ));
    }
    
    /**
     * 标记待办事项为完成
     * @param id 待办事项ID
     * @param request HTTP请求
     * @return 更新结果
     */
    @PutMapping("/{id}/complete")
    public ResponseEntity<Map<String, Object>> completeTodo(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Optional<Todo> todoOpt = todoRepository.findById(id);
        if (todoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Todo todo = todoOpt.get();
        
        // 检查权限
        if (!todo.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of(
                "success", false,
                "message", "无权限修改此待办事项"
            ));
        }
        
        todo.setStatus(Todo.Status.COMPLETED);
        todo.setCompletedAt(LocalDateTime.now());
        todo.setUpdatedAt(LocalDateTime.now());
        
        Todo savedTodo = todoRepository.save(todo);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "待办事项已完成",
            "todo", convertToMap(savedTodo)
        ));
    }
    
    /**
     * 删除待办事项
     * @param id 待办事项ID
     * @param request HTTP请求
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteTodo(
            @PathVariable Long id,
            HttpServletRequest request) {
        
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        Optional<Todo> todoOpt = todoRepository.findById(id);
        if (todoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Todo todo = todoOpt.get();
        
        // 检查权限（只能删除自己的待办事项）
        if (!todo.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of(
                "success", false,
                "message", "无权限删除此待办事项"
            ));
        }
        
        todoRepository.delete(todo);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "待办事项删除成功"
        ));
    }
    
    /**
     * 获取待办事项统计信息
     * @param request HTTP请求
     * @return 统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getTodoStats(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.unauthorized().body(Map.of(
                "success", false,
                "message", "用户未认证"
            ));
        }
        
        long totalCount = todoRepository.countByUserId(userId);
        long pendingCount = todoRepository.countByUserIdAndStatus(userId, Todo.Status.PENDING);
        long inProgressCount = todoRepository.countByUserIdAndStatus(userId, Todo.Status.IN_PROGRESS);
        long completedCount = todoRepository.countByUserIdAndStatus(userId, Todo.Status.COMPLETED);
        
        long todoCount = todoRepository.countByUserIdAndType(userId, Todo.TodoType.TODO);
        long wishCount = todoRepository.countByUserIdAndType(userId, Todo.TodoType.WISH);
        
        long highPriorityCount = todoRepository.countByUserIdAndPriority(userId, Todo.Priority.HIGH);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "stats", Map.of(
                "totalCount", totalCount,
                "pendingCount", pendingCount,
                "inProgressCount", inProgressCount,
                "completedCount", completedCount,
                "todoCount", todoCount,
                "wishCount", wishCount,
                "highPriorityCount", highPriorityCount,
                "completionRate", totalCount > 0 ? (double) completedCount / totalCount * 100 : 0
            )
        ));
    }
    
    /**
     * 将Todo实体转换为Map
     * @param todo 待办事项实体
     * @return Map格式的待办事项数据
     */
    private Map<String, Object> convertToMap(Todo todo) {
        return Map.of(
            "id", todo.getId(),
            "userId", todo.getUserId(),
            "title", todo.getTitle(),
            "description", todo.getDescription() != null ? todo.getDescription() : "",
            "type", todo.getType().toString(),
            "priority", todo.getPriority().toString(),
            "status", todo.getStatus().toString(),
            "dueDate", todo.getDueDate() != null ? todo.getDueDate().toString() : null,
            "completedAt", todo.getCompletedAt(),
            "createdAt", todo.getCreatedAt(),
            "updatedAt", todo.getUpdatedAt()
        );
    }
    
    // 内部类定义请求体结构
    public static class CreateTodoRequest {
        private String title;
        private String description;
        private String type;
        private String priority;
        private String dueDate;
        
        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }
        public String getDueDate() { return dueDate; }
        public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    }
    
    public static class UpdateTodoRequest {
        private String title;
        private String description;
        private String type;
        private String priority;
        private String status;
        private String dueDate;
        
        // Getters and Setters
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getDueDate() { return dueDate; }
        public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    }
}