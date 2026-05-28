package com.shop.clothing_store.controller.user;

import com.shop.clothing_store.model.Product;
import com.shop.clothing_store.model.Review;
import com.shop.clothing_store.model.User;
import com.shop.clothing_store.repository.ProductRepository;
import com.shop.clothing_store.repository.ReviewRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Controller
public class ReviewController {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ProductRepository productRepository;

    @PostMapping("/reviews/add/{productId}")
    public String addReview(@PathVariable Integer productId,
                            @RequestParam Integer rating,
                            @RequestParam String comment,
                            HttpSession session) {

        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return "redirect:/shop";

        Review review = new Review();
        review.setProduct(product);
        review.setRating(rating);
        review.setComment(comment);
        review.setStatus(1);
        review.setCreatedAt(LocalDateTime.now());

        // Gắn user nếu đã đăng nhập
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser != null) {
            review.setUser(currentUser);
        }

        reviewRepository.save(review);
        return "redirect:/shop/detail/" + productId + "#reviews";
    }
}
