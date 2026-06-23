package com.shop.clothing_store.repository;

import com.shop.clothing_store.model.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Integer> {
    List<ActivityLog> findAllByOrderByCreatedAtDesc();
}
