package com.shop.clothing_store.controller.admin;

import com.shop.clothing_store.model.Review;
import com.shop.clothing_store.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/reviews")
public class AdminReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @GetMapping
    public String index(Model model) {
        List<Review> reviews = reviewRepository.findAll();
        // Sort by createdAt desc
        reviews.sort((a, b) -> {
            if (a.getCreatedAt() == null) return 1;
            if (b.getCreatedAt() == null) return -1;
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        });
        model.addAttribute("reviews", reviews);
        model.addAttribute("activePage", "reviews");
        return "admin/reviews/list";
    }

    // Ẩn/hiện đánh giá
    @PostMapping("/toggle/{id}")
    public String toggle(@PathVariable Integer id) {
        reviewRepository.findById(id).ifPresent(r -> {
            r.setStatus(r.getStatus() != null && r.getStatus() == 1 ? 0 : 1);
            reviewRepository.save(r);
        });
        return "redirect:/admin/reviews?success";
    }

    // Xóa đánh giá
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        reviewRepository.deleteById(id);
        return "redirect:/admin/reviews?deleted";
    }
}
