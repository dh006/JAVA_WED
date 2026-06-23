package com.shop.clothing_store.controller.admin;

import com.shop.clothing_store.model.Review;
import com.shop.clothing_store.repository.ReviewRepository;
import com.shop.clothing_store.service.ActivityLogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/reviews")
public class AdminReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ActivityLogService logService;

    // ==========================
    // 1. Danh sách đánh giá
    // ==========================
    @GetMapping
    public String index(@RequestParam(value = "status", required = false) Integer status,
                        @RequestParam(value = "rating", required = false) Integer rating,
                        Model model) {

        List<Review> reviews;
        if (status != null) {
            reviews = reviewRepository.findByStatusOrderByCreatedAtDesc(status);
        } else {
            reviews = reviewRepository.findAllByOrderByCreatedAtDesc();
        }

        // Filter thêm theo rating nếu có
        if (rating != null) {
            final int r = rating;
            reviews = reviews.stream()
                .filter(rv -> rv.getRating() != null && rv.getRating().equals(r))
                .toList();
        }

        long totalVisible = reviews.stream().filter(r -> r.getStatus() != null && r.getStatus() == 1).count();
        long totalHidden  = reviews.stream().filter(r -> r.getStatus() == null || r.getStatus() == 0).count();
        long totalPending = reviews.stream().filter(r -> r.getStatus() != null && r.getStatus() == 2).count();

        model.addAttribute("reviews", reviews);
        model.addAttribute("totalAll", reviews.size());
        model.addAttribute("totalVisible", totalVisible);
        model.addAttribute("totalHidden", totalHidden);
        model.addAttribute("totalPending", totalPending);
        model.addAttribute("filterStatus", status);
        model.addAttribute("filterRating", rating);
        model.addAttribute("activePage", "reviews");
        return "admin/reviews/list";
    }

    // ==========================
    // 2. Phê duyệt / Ẩn (Toggle)
    // ==========================
    @Transactional
    @PostMapping("/toggle/{id}")
    public String toggle(@PathVariable Integer id, HttpSession session) {
        reviewRepository.findById(id).ifPresent(r -> {
            int newStatus = (r.getStatus() != null && r.getStatus() == 1) ? 0 : 1;
            r.setStatus(newStatus);
            reviewRepository.save(r);
            logService.log(session, "TOGGLE_REVIEW",
                (newStatus == 1 ? "Đã hiển thị" : "Đã ẩn") + " đánh giá ID: " + id
                + (r.getProduct() != null ? " - Sản phẩm: " + r.getProduct().getName() : ""));
        });
        return "redirect:/admin/reviews?success";
    }

    // ==========================
    // 3. Phê duyệt hàng loạt
    // ==========================
    @Transactional
    @PostMapping("/approve-all")
    public String approveAll(HttpSession session) {
        List<Review> pending = reviewRepository.findAllByOrderByCreatedAtDesc()
            .stream().filter(r -> r.getStatus() == null || r.getStatus() == 0).toList();
        pending.forEach(r -> r.setStatus(1));
        reviewRepository.saveAll(pending);
        logService.log(session, "APPROVE_ALL_REVIEWS", "Đã phê duyệt " + pending.size() + " đánh giá.");
        return "redirect:/admin/reviews?success";
    }

    // ==========================
    // 4. Phản hồi của admin
    // ==========================
    @Transactional
    @PostMapping("/reply/{id}")
    public String reply(@PathVariable Integer id,
                        @RequestParam String adminReply,
                        HttpSession session) {
        reviewRepository.findById(id).ifPresent(r -> {
            r.setAdminReply(adminReply != null && !adminReply.isBlank() ? adminReply.trim() : null);
            reviewRepository.save(r);
            logService.log(session, "REPLY_REVIEW",
                "Đã trả lời đánh giá ID: " + id
                + (r.getProduct() != null ? " - Sản phẩm: " + r.getProduct().getName() : ""));
        });
        return "redirect:/admin/reviews?success";
    }

    // ==========================
    // 5. Xóa đánh giá
    // ==========================
    @Transactional
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, HttpSession session) {
        reviewRepository.findById(id).ifPresent(r -> {
            logService.log(session, "DELETE_REVIEW",
                "Đã xóa đánh giá ID: " + id
                + " của " + (r.getUser() != null ? r.getUser().getName() : "ẩn danh")
                + (r.getProduct() != null ? " - Sản phẩm: " + r.getProduct().getName() : ""));
            reviewRepository.deleteById(id);
        });
        return "redirect:/admin/reviews?deleted";
    }
}
