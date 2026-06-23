package com.shop.clothing_store.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "shipping_settings")
public class ShippingSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Tên khu vực giao hàng (VD: Nội thành HCM, Miền Bắc, Toàn quốc)
    @Column(name = "region_name", nullable = false)
    private String regionName;

    // Tỉnh / thành phố áp dụng (có thể để trống = áp dụng chung)
    @Column(name = "province")
    private String province;

    // Phí vận chuyển
    @Column(name = "shipping_fee", nullable = false)
    private BigDecimal shippingFee = BigDecimal.ZERO;

    // Miễn phí từ giá trị đơn hàng này trở lên (null = không miễn phí)
    @Column(name = "free_from_amount")
    private BigDecimal freeFromAmount;

    // Thời gian giao hàng ước tính (số ngày)
    @Column(name = "estimated_days")
    private Integer estimatedDays;

    // Ghi chú / mô tả thêm
    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    @Column(name = "status", columnDefinition = "INT DEFAULT 1")
    private Integer status = 1;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // ===== GETTER SETTER =====

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }

    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }

    public BigDecimal getShippingFee() { return shippingFee; }
    public void setShippingFee(BigDecimal shippingFee) { this.shippingFee = shippingFee; }

    // Alias cho template list.html (dùng zone.fee)
    public BigDecimal getFee() { return shippingFee; }

    // Alias cho template list.html (dùng zone.name)
    public String getName() { return regionName; }

    public BigDecimal getFreeFromAmount() { return freeFromAmount; }
    public void setFreeFromAmount(BigDecimal freeFromAmount) { this.freeFromAmount = freeFromAmount; }

    public Integer getEstimatedDays() { return estimatedDays; }
    public void setEstimatedDays(Integer estimatedDays) { this.estimatedDays = estimatedDays; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
