package com.shop.clothing_store.controller.admin;

import com.shop.clothing_store.model.ShippingSetting;
import com.shop.clothing_store.repository.ShippingSettingRepository;
import com.shop.clothing_store.service.ActivityLogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/shipping")
public class AdminShippingController {

    @Autowired
    private ShippingSettingRepository shippingSettingRepository;

    @Autowired
    private ActivityLogService logService;

    // ==========================
    // 1. Danh sách khu vực
    // ==========================
    @GetMapping
    public String index(Model model) {
        List<ShippingSetting> zones = shippingSettingRepository.findAllByOrderByRegionNameAsc();
        model.addAttribute("shippingZones", zones);
        model.addAttribute("activePage", "shipping");
        return "admin/shipping/list";
    }

    // ==========================
    // 2. Form thêm mới
    // ==========================
    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("shipping", new ShippingSetting());
        model.addAttribute("activePage", "shipping");
        return "admin/shipping/create";
    }

    // ==========================
    // 3. Lưu khu vực mới
    // ==========================
    @PostMapping("/store")
    public String store(@ModelAttribute ShippingSetting shipping, HttpSession session) {
        shippingSettingRepository.save(shipping);
        logService.log(session, "CREATE_SHIPPING",
            "Đã thêm khu vực vận chuyển: " + shipping.getRegionName()
            + " | Phí: " + shipping.getShippingFee() + " ₫");
        return "redirect:/admin/shipping?success";
    }

    // ==========================
    // 4. Form chỉnh sửa
    // ==========================
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        ShippingSetting shipping = shippingSettingRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy khu vực ID: " + id));
        model.addAttribute("shipping", shipping);
        model.addAttribute("activePage", "shipping");
        return "admin/shipping/edit";
    }

    // ==========================
    // 5. Cập nhật khu vực
    // ==========================
    @PostMapping("/update/{id}")
    public String update(@PathVariable Integer id,
                         @ModelAttribute ShippingSetting shipping,
                         HttpSession session) {
        ShippingSetting existing = shippingSettingRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Không tìm thấy khu vực ID: " + id));

        existing.setRegionName(shipping.getRegionName());
        existing.setProvince(shipping.getProvince());
        existing.setShippingFee(shipping.getShippingFee());
        existing.setFreeFromAmount(shipping.getFreeFromAmount());
        existing.setEstimatedDays(shipping.getEstimatedDays());
        existing.setNote(shipping.getNote());
        existing.setStatus(shipping.getStatus());
        shippingSettingRepository.save(existing);

        logService.log(session, "UPDATE_SHIPPING",
            "Đã cập nhật khu vực: " + existing.getRegionName()
            + " | Phí: " + existing.getShippingFee() + " ₫");
        return "redirect:/admin/shipping?success";
    }

    // ==========================
    // 6. Xóa khu vực
    // ==========================
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, HttpSession session) {
        shippingSettingRepository.findById(id).ifPresent(s -> {
            logService.log(session, "DELETE_SHIPPING",
                "Đã xóa khu vực vận chuyển: " + s.getRegionName());
            shippingSettingRepository.deleteById(id);
        });
        return "redirect:/admin/shipping?deleted";
    }

    // ==========================
    // 7. Bật / Tắt nhanh trạng thái
    // ==========================
    @PostMapping("/toggle/{id}")
    public String toggle(@PathVariable Integer id, HttpSession session) {
        shippingSettingRepository.findById(id).ifPresent(s -> {
            s.setStatus(s.getStatus() == 1 ? 0 : 1);
            shippingSettingRepository.save(s);
            logService.log(session, "TOGGLE_SHIPPING",
                "Đã " + (s.getStatus() == 1 ? "bật" : "tắt") + " khu vực: " + s.getRegionName());
        });
        return "redirect:/admin/shipping?success";
    }
}
