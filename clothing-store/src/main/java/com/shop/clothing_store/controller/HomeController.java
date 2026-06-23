package com.shop.clothing_store.controller;

import com.shop.clothing_store.repository.CategoryRepository;
import com.shop.clothing_store.repository.ProductRepository;
import com.shop.clothing_store.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BannerService bannerService;

    @Autowired
    private CategoryRepository categoryRepository;

    @GetMapping("/")
    public String home(Model model) {
        // Sản phẩm mới nhất
        try {
            model.addAttribute("latestProducts",
                productRepository.findTop8ByIsNewAndStatusOrderByCreatedAtDesc(1, 1));
        } catch (Exception e) {
            model.addAttribute("latestProducts", java.util.Collections.emptyList());
        }

        // Banner hero (vị trí home_hero, đang active)
        try {
            model.addAttribute("heroBanners",
                bannerService.getActiveBannersByPosition("home_hero"));
            model.addAttribute("midBanners",
                bannerService.getActiveBannersByPosition("home_mid"));
        } catch (Exception e) {
            model.addAttribute("heroBanners", java.util.Collections.emptyList());
            model.addAttribute("midBanners", java.util.Collections.emptyList());
        }

        // Danh mục cho section category
        try {
            model.addAttribute("categories",
                categoryRepository.findAll().stream()
                    .filter(c -> c.getStatus() != null && c.getStatus() == 1)
                    .limit(6)
                    .toList());
        } catch (Exception e) {
            model.addAttribute("categories", java.util.Collections.emptyList());
        }

        // Sản phẩm khuyến mãi
        try {
            model.addAttribute("saleProducts",
                productRepository.findSaleProducts().stream().limit(4).toList());
        } catch (Exception e) {
            model.addAttribute("saleProducts", java.util.Collections.emptyList());
        }

        model.addAttribute("activePage", "home");
        return "user/home/index";
    }
}
