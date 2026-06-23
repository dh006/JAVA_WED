package com.shop.clothing_store.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shop.clothing_store.model.Banner;

import java.util.List;

@Repository
public interface BannerRepository extends JpaRepository<Banner, Integer> {

    // Lấy banner đang active theo vị trí, sắp xếp theo thứ tự
    List<Banner> findByPositionAndStatusOrderBySortOrderAsc(String position, Integer status);

    // Lấy tất cả banner đang active
    List<Banner> findByStatusOrderBySortOrderAsc(Integer status);
}
