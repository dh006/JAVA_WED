package com.shop.clothing_store.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.shop.clothing_store.model.Review;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {

    List<Review> findByProductIdAndStatusOrderByCreatedAtDesc(Integer productId, Integer status);

    List<Review> findByProductIdOrderByCreatedAtDesc(Integer productId);

    long countByProductIdAndStatus(Integer productId, Integer status);

    boolean existsByProductIdAndUserId(Integer productId, Integer userId);

    List<Review> findByStatusOrderByCreatedAtDesc(Integer status);

    List<Review> findAllByOrderByCreatedAtDesc();

    @Query("SELECT COALESCE(AVG(r.rating), 0) FROM Review r WHERE r.product.id = :productId AND r.status = 1")
    Double avgRatingByProductId(Integer productId);

    Optional<Review> findByProductIdAndUserId(Integer productId, Integer userId);
}
