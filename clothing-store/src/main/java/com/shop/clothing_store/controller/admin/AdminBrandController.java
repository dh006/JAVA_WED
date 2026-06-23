package com.shop.clothing_store.controller.admin;

import com.shop.clothing_store.model.Brand;
import com.shop.clothing_store.repository.BrandRepository;
import com.shop.clothing_store.repository.ProductRepository;
import com.shop.clothing_store.service.ActivityLogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/admin/brands")
public class AdminBrandController {

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ActivityLogService logService;

    private final String UPLOAD_DIR = "uploads/";

    @GetMapping
    public String index(Model model) {
        List<Brand> brands = brandRepository.findAll();
        model.addAttribute("brands", brands);
        model.addAttribute("activePage", "brands");
        return "admin/brands/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("brand", new Brand());
        model.addAttribute("activePage", "brands");
        return "admin/brands/create";
    }

    @PostMapping("/store")
    public String store(@ModelAttribute Brand brand,
                        @RequestParam(value = "logoFile", required = false) MultipartFile logoFile,
                        HttpSession session) throws IOException {
        
        if (logoFile != null && !logoFile.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + logoFile.getOriginalFilename();
            saveFile(logoFile, fileName);
            brand.setImage("/uploads/" + fileName);
        }

        if (brand.getSlug() == null || brand.getSlug().isBlank()) {
            brand.setSlug(brand.getName().toLowerCase().replaceAll("[^a-z0-9]", "-").replaceAll("-+", "-"));
        }

        brandRepository.save(brand);
        logService.log(session, "CREATE_BRAND", "Đã thêm thương hiệu mới: " + brand.getName() + " (ID: " + brand.getId() + ")");
        return "redirect:/admin/brands?success";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        Brand brand = brandRepository.findById(id).orElse(null);
        if (brand == null) return "redirect:/admin/brands";
        model.addAttribute("brand", brand);
        model.addAttribute("activePage", "brands");
        return "admin/brands/edit";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Integer id,
                         @ModelAttribute Brand brand,
                         @RequestParam(value = "logoFile", required = false) MultipartFile logoFile,
                         HttpSession session) throws IOException {

        Brand old = brandRepository.findById(id).orElse(null);
        if (old != null) {
            old.setName(brand.getName());
            old.setSlug(brand.getSlug() == null || brand.getSlug().isBlank() ? old.getSlug() : brand.getSlug());
            old.setStatus(brand.getStatus());
            old.setDescription(brand.getDescription());

            if (logoFile != null && !logoFile.isEmpty()) {
                String fileName = UUID.randomUUID() + "_" + logoFile.getOriginalFilename();
                saveFile(logoFile, fileName);
                old.setImage("/uploads/" + fileName);
            } else if (brand.getImage() != null) {
                old.setImage(brand.getImage());
            }

            brandRepository.save(old);
            logService.log(session, "UPDATE_BRAND", "Đã cập nhật thương hiệu: " + old.getName() + " (ID: " + old.getId() + ")");
        }

        return "redirect:/admin/brands?success";
    }

    @Transactional
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, HttpSession session) {
        brandRepository.findById(id).ifPresent(b -> {
            // Gỡ null brand_id trong tất cả sản phẩm liên kết
            List<com.shop.clothing_store.model.Product> linked = productRepository.findByBrandId(id);
            if (linked != null && !linked.isEmpty()) {
                linked.forEach(p -> p.setBrand(null));
                productRepository.saveAll(linked);
            }
            brandRepository.deleteById(id);
            logService.log(session, "DELETE_BRAND",
                "Đã xóa thương hiệu: " + b.getName() + " (ID: " + id + ")"
                + (linked != null && !linked.isEmpty() ? " — " + linked.size() + " sản phẩm đã được gỡ liên kết" : ""));
        });
        return "redirect:/admin/brands?deleted";
    }

    private void saveFile(MultipartFile file, String fileName) throws IOException {
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        try (var inputStream = file.getInputStream()) {
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}