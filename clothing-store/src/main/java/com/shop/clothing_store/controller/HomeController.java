package com.shop.clothing_store.controller;

import com.shop.clothing_store.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private ProductRepository productRepository;

    // Trang chủ → hiển thị giao diện người dùng
    @GetMapping("/")
    public String home(Model model) {
        try {
            model.addAttribute("latestProducts",
                productRepository.findTop8ByIsNewAndStatusOrderByCreatedAtDesc(1, 1));
        } catch (Exception e) {
            model.addAttribute("latestProducts", java.util.Collections.emptyList());
        }
        model.addAttribute("activePage", "home");
        return "user/home/index";
    }
}
