package com.shop.clothing_store.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shop.clothing_store.model.Review;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {

    List<Review> findByProductIdAndStatusOrderByCreatedAtDesc(Integer productId, Integer status);

    long countByProductIdAndStatus(Integer productId, Integer status);
}