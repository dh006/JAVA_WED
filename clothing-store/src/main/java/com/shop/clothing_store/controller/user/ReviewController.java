package com.shop.clothing_store.controller.user;

import com.shop.clothing_store.model.Product;
import com.shop.clothing_store.model.Review;
import com.shop.clothing_store.model.User;
import com.shop.clothing_store.repository.ProductRepository;
import com.shop.clothing_store.repository.ReviewRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    @PostMapping("/reviews/add/{productId}")
    public String addReview(@PathVariable Integer productId,
                            @RequestParam Integer rating,
                            @RequestParam String comment,
                            HttpSession session) {

        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return "redirect:/shop";

        // Phải đăng nhập mới được đánh giá
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login?redirect=/shop/detail/" + productId;
        }

        // Mỗi user chỉ được đánh giá 1 lần / sản phẩm — nếu đã có thì cập nhật
        Review review = reviewRepository
            .findByProductIdAndUserId(productId, currentUser.getId())
            .orElse(new Review());

        review.setProduct(product);
        review.setUser(currentUser);
        review.setRating(Math.max(1, Math.min(5, rating)));   // clamp 1–5
        review.setComment(comment != null ? comment.trim() : "");
        review.setStatus(1);  // hiển thị ngay

        reviewRepository.save(review);
        return "redirect:/shop/detail/" + productId + "#reviews";
    }
}
