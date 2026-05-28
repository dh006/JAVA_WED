package com.shop.clothing_store.model;

import jakarta.persistence.*;

@Entity
@Table(name = "product_attributes")
public class ProductAttribute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String color;
    private String size;
    private String skuVariant;
    private Integer stockQuantity;
    private Double priceOverride;
    private String imageVariant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    // ================= Getter Setter =================

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getSkuVariant() { return skuVariant; }
    public void setSkuVariant(String skuVariant) { this.skuVariant = skuVariant; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public Double getPriceOverride() { return priceOverride; }
    public void setPriceOverride(Double priceOverride) { this.priceOverride = priceOverride; }

    public String getImageVariant() { return imageVariant; }
    public void setImageVariant(String imageVariant) { this.imageVariant = imageVariant; }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }
}