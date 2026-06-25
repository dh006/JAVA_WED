package com.shop.clothing_store.controller.user;

import com.shop.clothing_store.model.User;
import com.shop.clothing_store.repository.OrderRepository;
import com.shop.clothing_store.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Controller
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ===================== TRANG CÁ NHÂN =====================
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        user = userRepository.findById(user.getId()).orElse(user);
        session.setAttribute("currentUser", user);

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
        session.setAttribute("currentUser", user);
        return "redirect:/profile?success";
    }

    // ===================== CẬP NHẬT AVATAR =====================
    @PostMapping("/profile/update-avatar")
    public String updateAvatar(
            @RequestParam(required = false) String avatarUrl,
            @RequestParam(name = "avatarFile", required = false) MultipartFile avatarFile,
            HttpSession session) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        try {
            if (avatarFile != null && !avatarFile.isEmpty()) {
                if (avatarFile.getSize() > 5 * 1024 * 1024) {
                    return "redirect:/profile?avatarError=size";
                }
                // Lưu vào uploads/avatars/ ở root project (khớp với WebConfig file:uploads/)
                String uploadDir = "uploads/avatars/";
                java.io.File dir = new java.io.File(uploadDir);
                if (!dir.exists()) dir.mkdirs();

                String ext = getFileExtension(avatarFile.getOriginalFilename());
                String fileName = "avatar_" + user.getId() + "_"
                        + UUID.randomUUID().toString().substring(0, 8) + ext;
                Path filePath = Paths.get(uploadDir + fileName);
                Files.write(filePath, avatarFile.getBytes());

                user.setAvatar("/uploads/avatars/" + fileName);

            } else if (avatarUrl != null && !avatarUrl.isBlank()) {
                String url = avatarUrl.trim();
                if ((url.startsWith("http://") || url.startsWith("https://")) && url.length() <= 1000) {
                    user.setAvatar(url);
                } else {
                    return "redirect:/profile?avatarError=url";
                }
            }

            userRepository.save(user);
            session.setAttribute("currentUser", user);

        } catch (IOException e) {
            return "redirect:/profile?avatarError=upload";
        }

        return "redirect:/profile?avatarSuccess";
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) return ".jpg";
        return filename.substring(filename.lastIndexOf(".")).toLowerCase();
    }

    // ===================== ĐỔI MẬT KHẨU =====================
    @PostMapping("/profile/change-password")
    public String changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            HttpSession session) {

        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        // Verify mật khẩu hiện tại qua BCrypt
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            return "redirect:/profile?pwError=wrong";
        }

        if (!newPassword.equals(confirmPassword)) {
            return "redirect:/profile?pwError=mismatch";
        }

        if (newPassword.length() < 6) {
            return "redirect:/profile?pwError=short";
        }

        // Encode mật khẩu mới trước khi lưu
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        session.setAttribute("currentUser", user);
        return "redirect:/profile?pwSuccess";
    }

    // ===================== LỊCH SỬ ĐƠN HÀNG =====================
    @GetMapping("/order-history")
    public String orderHistory(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        model.addAttribute("orders",
            orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId()));
        model.addAttribute("activePage", "orders");
        return "user/profile/order-history";
    }

    // ===================== HỦY ĐƠN HÀNG (user) =====================
    @PostMapping("/order-cancel/{id}")
    public String cancelOrder(@PathVariable Integer id, HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        orderRepository.findByIdWithItems(id).ifPresent(order -> {
            // Chỉ cho phép hủy khi đang chờ xác nhận (status = 0)
            if (order.getUser() != null
                    && order.getUser().getId().equals(user.getId())
                    && order.getStatus() == 0) {
                order.setStatus(4); // 4 = Đã hủy
                orderRepository.save(order);
            }
        });

        return "redirect:/order-detail/" + id;
    }

    // ===================== CHI TIẾT ĐƠN HÀNG =====================
    @GetMapping("/order-detail/{id}")
    public String orderDetail(@PathVariable Integer id,
                              HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        orderRepository.findByIdWithItems(id).ifPresent(order -> {
            if (order.getUser() != null && order.getUser().getId().equals(user.getId())) {
                model.addAttribute("order", order);
            }
        });

        if (!model.containsAttribute("order") || model.getAttribute("order") == null) {
            return "redirect:/order-history";
        }

        return "user/profile/order-detail";
    }
}
