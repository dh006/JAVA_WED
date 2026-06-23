package com.shop.clothing_store.service;

import com.shop.clothing_store.model.ActivityLog;
import com.shop.clothing_store.model.User;
import com.shop.clothing_store.repository.ActivityLogRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActivityLogService {

    @Autowired
    private ActivityLogRepository activityLogRepository;

    public void log(String username, String action, String description) {
        ActivityLog log = new ActivityLog();
        log.setUsername(username != null ? username : "System");
        log.setAction(action);
        log.setDescription(description);
        activityLogRepository.save(log);
    }

    public void log(HttpSession session, String action, String description) {
        String username = "Anonymous";
        if (session != null) {
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser != null) {
                username = currentUser.getName() + " (" + currentUser.getEmail() + ")";
            }
        }
        log(username, action, description);
    }

    public List<ActivityLog> getAllLogs() {
        return activityLogRepository.findAllByOrderByCreatedAtDesc();
    }
}
