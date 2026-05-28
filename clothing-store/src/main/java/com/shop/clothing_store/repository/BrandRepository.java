package com.shop.clothing_store.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.shop.clothing_store.model.Brand;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Integer> {

}