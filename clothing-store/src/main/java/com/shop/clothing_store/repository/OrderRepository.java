package com.shop.clothing_store.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.shop.clothing_store.model.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, Integer> {

    // ✅ Đếm số đơn theo trạng thái
    Long countByStatus(Integer status);

    // ✅ Tổng doanh thu
    @Query("SELECT COALESCE(SUM(o.grandTotal), 0) FROM Order o")
    BigDecimal sumGrandTotal();

    // ✅ Lấy n đơn mới nhất
    @Query("SELECT o FROM Order o ORDER BY o.createdAt DESC")
    List<Order> findTopNByOrderByCreatedAtDesc(Pageable pageable);

    default List<Order> findTopNByOrderByCreatedAtDesc(int n) {
        return findTopNByOrderByCreatedAtDesc(PageRequest.of(0, n));
    }

    // ✅ Lấy đơn hàng theo user (kèm items + product để tránh lazy load)
    @Query("SELECT DISTINCT o FROM Order o " +
           "LEFT JOIN FETCH o.items i " +
           "LEFT JOIN FETCH i.product " +
           "WHERE o.user.id = :userId ORDER BY o.createdAt DESC")
    List<Order> findByUserIdOrderByCreatedAtDesc(Integer userId);

    // ✅ Lấy đơn hàng theo user + giới hạn
    @Query("SELECT o FROM Order o WHERE o.user.id = :userId ORDER BY o.createdAt DESC")
    List<Order> findTop5ByUserIdOrderByCreatedAtDesc(Integer userId, Pageable pageable);

    // ✅ Doanh thu theo tháng trong năm hiện tại
    @Query("SELECT MONTH(o.createdAt), COALESCE(SUM(o.grandTotal), 0) FROM Order o " +
           "WHERE YEAR(o.createdAt) = :year AND o.status = 3 " +
           "GROUP BY MONTH(o.createdAt) ORDER BY MONTH(o.createdAt)")
    List<Object[]> revenueByMonth(Integer year);

    // ✅ Doanh thu theo ngày trong khoảng thời gian
    @Query("SELECT DATE(o.createdAt), COALESCE(SUM(o.grandTotal), 0) FROM Order o " +
           "WHERE o.createdAt >= :startDate AND o.status = 3 " +
           "GROUP BY DATE(o.createdAt) ORDER BY DATE(o.createdAt)")
    List<Object[]> revenueByDay(LocalDateTime startDate);

    // ✅ Tổng đơn hàng
    @Query("SELECT COUNT(o) FROM Order o")
    Long countAllOrders();

    // ✅ Top sản phẩm bán chạy
    @Query("SELECT oi.productName, SUM(oi.quantity) as total FROM OrderItem oi GROUP BY oi.productName ORDER BY total DESC")
    List<Object[]> topSellingProducts(Pageable pageable);

    // ✅ Top khách hàng mua nhiều
    @Query("SELECT o.customerName, o.customerEmail, COUNT(o) as count, COALESCE(SUM(o.grandTotal), 0) as total FROM Order o " +
           "GROUP BY o.customerName, o.customerEmail ORDER BY total DESC")
    List<Object[]> topCustomers(Pageable pageable);

    // ✅ Doanh thu tháng này
    @Query("SELECT COALESCE(SUM(o.grandTotal), 0) FROM Order o WHERE MONTH(o.createdAt) = :month AND YEAR(o.createdAt) = :year AND o.status = 3")
    BigDecimal revenueThisMonth(Integer month, Integer year);

    // ✅ Kiểm tra user đã mua sản phẩm thành công (status=3: đã giao)
    @Query("SELECT COUNT(oi) > 0 FROM OrderItem oi " +
           "WHERE oi.product.id = :productId AND oi.order.user.id = :userId AND oi.order.status = 3")
    boolean hasPurchasedProduct(Integer productId, Integer userId);

    // ✅ Load chi tiết đơn hàng kèm items + product (tránh LazyInitializationException)
    @Query("SELECT DISTINCT o FROM Order o " +
           "LEFT JOIN FETCH o.items i " +
           "LEFT JOIN FETCH i.product " +
           "WHERE o.id = :id")
    java.util.Optional<Order> findByIdWithItems(Integer id);
}