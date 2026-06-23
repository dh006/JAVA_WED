package com.shop.clothing_store.controller.admin;

import com.shop.clothing_store.repository.ActivityLogRepository;
import com.shop.clothing_store.service.ActivityLogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin/logs")
public class AdminActivityLogController {

    @Autowired
    private ActivityLogService logService;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @GetMapping
    public String index(@RequestParam(defaultValue = "500") int limit, Model model) {
        // Giới hạn số log hiển thị để tránh load quá nhiều
        model.addAttribute("logs",
            activityLogRepository.findAllByOrderByCreatedAtDesc()
                .stream().limit(limit).toList());
        model.addAttribute("totalLogs", activityLogRepository.count());
        model.addAttribute("limit", limit);
        model.addAttribute("activePage", "logs");
        return "admin/logs/list";
    }

    @Transactional
    @PostMapping("/clear")
    public String clear(HttpSession session) {
        long count = activityLogRepository.count();
        activityLogRepository.deleteAll();
        logService.log(session, "CLEAR_LOGS", "Đã xóa " + count + " bản ghi nhật ký.");
        return "redirect:/admin/logs?success";
    }
}
