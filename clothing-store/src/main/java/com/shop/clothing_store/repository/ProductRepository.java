package com.shop.clothing_store.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.shop.clothing_store.model.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    // ============================================================
    // Tối ưu hiệu năng: Lấy tất cả sản phẩm kèm Category, Brand, Attributes
    // Giúp tránh lỗi N+1 Query (Log Hibernate chạy liên tục)
    // ============================================================
    @Query("SELECT DISTINCT p FROM Product p " +
           "LEFT JOIN FETCH p.category " +
           "LEFT JOIN FETCH p.brand " +
           "LEFT JOIN FETCH p.attributes")
    List<Product> findAllOptimized();

    // =========================
    // Search theo tên
    // =========================
    List<Product> findByNameContainingIgnoreCase(String keyword);

    // =========================
    // Lọc theo status
    // =========================
    List<Product> findByStatus(Integer status);

    // =========================
    // Lọc theo category
    // =========================
    List<Product> findByCategoryId(Integer categoryId);

    // =========================
    // Lọc theo brand
    // =========================
    List<Product> findByBrandId(Integer brandId);

    // =========================
    // Lọc theo status + isNew
    // =========================
    List<Product> findTop8ByIsNewAndStatusOrderByCreatedAtDesc(Integer isNew, Integer status);

    // =========================
    // Sản phẩm nổi bật
    // =========================
    List<Product> findByIsFeaturedAndStatus(Integer isFeatured, Integer status);

    // =========================
    // Sản phẩm đang bán (status=1) - có phân trang
    // =========================
    Page<Product> findByStatus(Integer status, Pageable pageable);

    // =========================
    // Search + phân trang
    // =========================
    Page<Product> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    // =========================
    // Tìm theo category + status
    // =========================
    List<Product> findByCategoryIdAndStatus(Integer categoryId, Integer status);

    Page<Product> findByCategoryIdAndStatus(Integer categoryId, Integer status, Pageable pageable);

    // =========================
    // Tìm theo brand + status
    // =========================
    List<Product> findByBrandIdAndStatus(Integer brandId, Integer status);

    Page<Product> findByBrandIdAndStatus(Integer brandId, Integer status, Pageable pageable);

    // =========================
    // Sản phẩm có khuyến mãi (pricePromotion != null)
    // =========================
    @Query("SELECT p FROM Product p WHERE p.pricePromotion IS NOT NULL AND p.status = 1 ORDER BY p.createdAt DESC")
    List<Product> findSaleProducts();

    // =========================
    // Chi tiết sản phẩm — fetch attributes (tránh MultipleBagFetchException)
    // productImages được load riêng qua ProductImageRepository.findByProductId()
    // =========================
    @Query("SELECT p FROM Product p " +
           "LEFT JOIN FETCH p.category " +
           "LEFT JOIN FETCH p.brand " +
           "LEFT JOIN FETCH p.attributes " +
           "WHERE p.id = :id")
    java.util.Optional<Product> findByIdWithImages(Integer id);

}