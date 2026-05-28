package com.shop.clothing_store.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shop.clothing_store.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
}