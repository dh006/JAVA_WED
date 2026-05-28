package com.shop.clothing_store.controller.admin;

import com.shop.clothing_store.model.Banner;
import com.shop.clothing_store.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/banners")
public class BannerAdminController {

    @Autowired
    private BannerService bannerService;

    // 1. Hiển thị danh sách Banner (Khớp với phần th:each="banner : ${banners}")
    @GetMapping
    public String listBanners(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        
        // Trừ 1 vì PageRequest bắt đầu từ index 0
        Page<Banner> bannerPage = bannerService.findAll(PageRequest.of(page - 1, size));

        model.addAttribute("banners", bannerPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", bannerPage.getTotalPages());
        model.addAttribute("totalBanners", bannerPage.getTotalElements());
        model.addAttribute("activePage", "banners"); // Để active menu sidebar

        return "admin/banners/list"; 
    }

    // 2. Hiển thị form thêm mới
    @GetMapping("/create")
    public String showAddForm(Model model) {
        model.addAttribute("banner", new Banner());
        return "admin/banners/create";
    }

    // 3. Lưu Banner (Thêm mới hoặc Cập nhật)
    @PostMapping("/save")
    public String saveBanner(@ModelAttribute("banner") Banner banner) {
        bannerService.save(banner);
        return "redirect:/admin/banners?success";
    }

    // 4. Hiển thị form chỉnh sửa (Khớp với th:href="@{/admin/banners/edit/{id}}")
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Integer id, Model model) {
        Banner banner = bannerService.findById(id);
        model.addAttribute("banner", banner);
        return "admin/banners/edit";
    }

    // 5. Xóa Banner (Khớp với th:href="@{/admin/banners/delete/{id}}")
    @GetMapping("/delete/{id}")
    public String deleteBanner(@PathVariable("id") Integer id) {
        bannerService.deleteById(id);
        return "redirect:/admin/banners?deleted";
    }

    // 6. Ẩn/Hiện Banner (Nếu bạn dùng chức năng Toggle)
    @PostMapping("/toggle/{id}")
    public String toggleStatus(@PathVariable("id") Integer id) {
        bannerService.toggleStatus(id);
        return "redirect:/admin/banners";
    }
}