package com.shop.clothing_store.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.shop.clothing_store.model.OrderItem;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Integer> {

    /**
     * Null out the product_id FK on order items before deleting the product.
     * We preserve order history but unlink the product reference.
     */
    @Modifying
    @Query("UPDATE OrderItem oi SET oi.product = null, oi.attribute = null WHERE oi.product.id = :productId")
    void unlinkByProductId(Integer productId);
}
