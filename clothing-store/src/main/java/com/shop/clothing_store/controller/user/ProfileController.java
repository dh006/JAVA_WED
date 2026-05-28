package com.shop.clothing_store.controller.user;

import com.shop.clothing_store.model.User;
import com.shop.clothing_store.repository.OrderRepository;
import com.shop.clothing_store.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    // ===================== TRANG CÁ NHÂN =====================
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        // Lấy 5 đơn hàng gần nhất
        try {
            model.addAttribute("recentOrders",
                orderRepository.findTop5ByUserIdOrderByCreatedAtDesc(
                    user.getId(), PageRequest.of(0, 5)));
        } catch (Exception e) {
            model.addAttribute("recentOrders", java.util.Collections.emptyList());
        }

        model.addAttribute("activePage", "profile");
        return "user/profile/profile";
    }

    // ===================== CẬP NHẬT THÔNG TIN =====================
    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String name,
                                @RequestParam(required = false) String phone,
                                HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        user.setName(name);
        if (phone != null && !phone.isBlank()) user.setPhone(phone);
        userRepository.save(user);

        // Cập nhật lại session
        session.setAttribute("currentUser", user);
        return "redirect:/profile?success";
    }

    // ===================== LỊCH SỬ ĐƠN HÀNG =====================
    @GetMapping("/order-history")
    public String orderHistory(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        model.addAttribute("orders",
            orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId()));
        model.addAttribute("activePage", "profile");
        return "user/profile/order-history";
    }

    // ===================== CHI TIẾT ĐƠN HÀNG (USER) =====================
    @GetMapping("/order-detail/{id}")
    public String orderDetail(@PathVariable Integer id,
                              HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        orderRepository.findById(id).ifPresent(order -> {
            // Chỉ cho xem đơn của chính mình
            if (order.getUser() != null && order.getUser().getId().equals(user.getId())) {
                model.addAttribute("order", order);
            }
        });

        return "user/profile/order-detail";
    }
}
