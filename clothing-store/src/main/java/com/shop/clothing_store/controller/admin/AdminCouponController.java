package com.shop.clothing_store.controller.admin;

import com.shop.clothing_store.model.Coupon;
import com.shop.clothing_store.repository.CouponRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/coupons")
public class AdminCouponController {

    @Autowired
    private CouponRepository couponRepository;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("coupons", couponRepository.findAll());
        model.addAttribute("activePage", "coupons");
        return "admin/coupons/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("coupon", new Coupon());
        model.addAttribute("activePage", "coupons");
        return "admin/coupons/create";
    }

    @PostMapping("/store")
    public String store(@ModelAttribute Coupon coupon) {
        coupon.setStatus(1);
        couponRepository.save(coupon);
        return "redirect:/admin/coupons?success";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        Coupon coupon = couponRepository.findById(id).orElse(null);
        if (coupon == null) return "redirect:/admin/coupons";
        model.addAttribute("coupon", coupon);
        model.addAttribute("activePage", "coupons");
        return "admin/coupons/edit";
    }

    @PostMapping("/update/{id}")
    public String update(@PathVariable Integer id, @ModelAttribute Coupon coupon) {
        coupon.setId(id);
        couponRepository.save(coupon);
        return "redirect:/admin/coupons?success";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        couponRepository.deleteById(id);
        return "redirect:/admin/coupons?deleted";
    }

    @PostMapping("/toggle/{id}")
    public String toggle(@PathVariable Integer id) {
        couponRepository.findById(id).ifPresent(c -> {
            c.setStatus(c.getStatus() != null && c.getStatus() == 1 ? 0 : 1);
            couponRepository.save(c);
        });
        return "redirect:/admin/coupons?success";
    }
}
