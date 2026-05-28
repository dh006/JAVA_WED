package com.shop.clothing_store.repository;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shop.clothing_store.model.User;

public interface UserRepository extends JpaRepository<User, Integer> {
    long countByCreatedAtAfter(LocalDateTime dateTime);
    User findByEmail(String email);
    boolean existsByEmail(String email);
}