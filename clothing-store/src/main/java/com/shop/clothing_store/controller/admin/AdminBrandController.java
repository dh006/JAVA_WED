package com.shop.clothing_store.controller.admin;

import com.shop.clothing_store.model.Brand;
import com.shop.clothing_store.repository.BrandRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/brands")
public class AdminBrandController {

    @Autowired
    private BrandRepository brandRepository;

    @GetMapping
    public String index(Model model) {
        List<Brand> brands = brandRepository.findAll();
        model.addAttribute("brands", brands);
        return "admin/brands/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("brand", new Brand());
        return "admin/brands/create";
    }

    @PostMapping("/store")
    public String store(@ModelAttribute Brand brand) {
        brandRepository.save(brand);
        return "redirect:/admin/brands";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        Brand brand = brandRepository.findById(id).orElse(null);
        model.addAttribute("brand", brand);
        return "admin/brands/edit";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Integer id, @ModelAttribute Brand brand) {

        Brand old = brandRepository.findById(id).orElse(null);

        if (old != null) {
            old.setName(brand.getName());
            old.setSlug(brand.getSlug());
            old.setStatus(brand.getStatus());
            brandRepository.save(old);
        }

        return "redirect:/admin/brands";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        brandRepository.deleteById(id);
        return "redirect:/admin/brands";
    }
}