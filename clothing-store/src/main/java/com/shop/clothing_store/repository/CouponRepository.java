package com.shop.clothing_store.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shop.clothing_store.model.Coupon;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Integer> {

}