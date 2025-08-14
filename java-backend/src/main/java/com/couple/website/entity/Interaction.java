package com.couple.website.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "interactions")
public class Interaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InteractionType type;
    
    @Column(length = 500)
    @Size(max = 500, message = "内容长度不能超过500个字符")
    private String content;
    
    @Column(columnDefinition = "TEXT")
    private String response;
    
    @Column
    private Integer points = 0;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // 枚举类型定义
    public enum InteractionType {
        DAILY_CHECKIN("每日签到"),
        RANDOM_QUESTION("随机提问"),
        LOVE_LETTER("电子情书"),
        MOOD_SHARE("心情分享"),
        ANNIVERSARY_REMINDER("纪念日提醒");
        
        private final String displayName;
        
        InteractionType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    // 默认构造函数
    public Interaction() {}
    
    // 构造函数
    public Interaction(User user, InteractionType type, String content, String response, Integer points) {
        this.user = user;
        this.type = type;
        this.content = content;
        this.response = response;
        this.points = points;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public InteractionType getType() {
        return type;
    }
    
    public void setType(InteractionType type) {
        this.type = type;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public String getResponse() {
        return response;
    }
    
    public void setResponse(String response) {
        this.response = response;
    }
    
    public Integer getPoints() {
        return points;
    }
    
    public void setPoints(Integer points) {
        this.points = points;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Interaction that = (Interaction) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Interaction{" +
                "id=" + id +
                ", type=" + type +
                ", points=" + points +
                ", createdAt=" + createdAt +
                '}';
    }
}