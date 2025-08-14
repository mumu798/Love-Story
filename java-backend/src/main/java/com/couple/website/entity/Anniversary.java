package com.couple.website.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "anniversaries")
public class Anniversary {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(nullable = false)
    @NotNull(message = "纪念日日期不能为空")
    private LocalDate anniversaryDate;
    
    @Column(nullable = false)
    private Boolean isCore = false;
    
    @Column
    private Integer reminderDays = 3;
    
    @Column(length = 500)
    @Size(max = 500, message = "图片URL长度不能超过500个字符")
    private String imageUrl;
    
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // 默认构造函数
    public Anniversary() {}
    
    // 构造函数
    public Anniversary(String title, String description, LocalDate anniversaryDate, Boolean isCore, Integer reminderDays, String imageUrl) {
        this.title = title;
        this.description = description;
        this.anniversaryDate = anniversaryDate;
        this.isCore = isCore;
        this.reminderDays = reminderDays;
        this.imageUrl = imageUrl;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDate getAnniversaryDate() {
        return anniversaryDate;
    }
    
    public void setAnniversaryDate(LocalDate anniversaryDate) {
        this.anniversaryDate = anniversaryDate;
    }
    
    public Boolean getIsCore() {
        return isCore;
    }
    
    public void setIsCore(Boolean isCore) {
        this.isCore = isCore;
    }
    
    public Integer getReminderDays() {
        return reminderDays;
    }
    
    public void setReminderDays(Integer reminderDays) {
        this.reminderDays = reminderDays;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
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
        Anniversary that = (Anniversary) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return "Anniversary{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", anniversaryDate=" + anniversaryDate +
                ", isCore=" + isCore +
                ", createdAt=" + createdAt +
                '}';
    }
}