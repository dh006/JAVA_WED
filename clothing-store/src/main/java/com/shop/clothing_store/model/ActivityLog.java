package com.shop.clothing_store.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "activity_logs")
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "action", nullable = false)
    private String action;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // ===== GETTER SETTER =====

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    // Alias cho template (dùng log.adminName)
    public String getAdminName() { return username; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    // Trả về loại action đơn giản (CREATE/UPDATE/DELETE/LOGIN) từ action string đầy đủ
    public String getActionType() {
        if (action == null) return "OTHER";
        String upper = action.toUpperCase();
        if (upper.contains("CREATE") || upper.contains("ADD")) return "CREATE";
        if (upper.contains("UPDATE") || upper.contains("EDIT")) return "UPDATE";
        if (upper.contains("DELETE") || upper.contains("REMOVE") || upper.contains("TRASH")) return "DELETE";
        if (upper.contains("LOGIN") || upper.contains("LOGOUT")) return "LOGIN";
        if (upper.contains("RESTORE")) return "RESTORE";
        if (upper.contains("TOGGLE") || upper.contains("APPROVE") || upper.contains("REPLY")) return "UPDATE";
        return "OTHER";
    }

    // Trả về tên đối tượng từ action
    public String getEntityType() {
        if (action == null) return "—";
        String upper = action.toUpperCase();
        if (upper.contains("PRODUCT")) return "Sản phẩm";
        if (upper.contains("ORDER")) return "Đơn hàng";
        if (upper.contains("USER")) return "Người dùng";
        if (upper.contains("CATEGORY")) return "Danh mục";
        if (upper.contains("BRAND")) return "Thương hiệu";
        if (upper.contains("BANNER")) return "Banner";
        if (upper.contains("COUPON")) return "Mã giảm giá";
        if (upper.contains("REVIEW")) return "Đánh giá";
        if (upper.contains("SHIPPING")) return "Vận chuyển";
        if (upper.contains("LOGIN") || upper.contains("LOGOUT")) return "Auth";
        return "Hệ thống";
    }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
