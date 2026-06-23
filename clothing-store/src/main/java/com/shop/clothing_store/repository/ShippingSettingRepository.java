package com.shop.clothing_store.repository;

import com.shop.clothing_store.model.ShippingSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShippingSettingRepository extends JpaRepository<ShippingSetting, Integer> {

    List<ShippingSetting> findByStatus(Integer status);

    List<ShippingSetting> findAllByOrderByRegionNameAsc();

    Optional<ShippingSetting> findByRegionName(String regionName);
}
