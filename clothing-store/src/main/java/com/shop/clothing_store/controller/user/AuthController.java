package com.shop.clothing_store.controller.user;

import com.shop.clothing_store.model.User;
import com.shop.clothing_store.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CartController cartController;  // để merge giỏ hàng khi đăng nhập

    // ===================== LOGIN =====================

    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        // Nếu đã đăng nhập rồi thì redirect
        if (session.getAttribute("currentUser") != null) {
            User user = (User) session.getAttribute("currentUser");
            return user.getRole() != null && user.getRole() == 1
                    ? "redirect:/admin/dashboard"
                    : "redirect:/";
        }
        return "user/auth/login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {

        User user = userRepository.findByEmail(email);

        // Kiểm tra tài khoản tồn tại
        if (user == null) {
            model.addAttribute("error", "Email không tồn tại trong hệ thống.");
            return "user/auth/login";
        }

        // Kiểm tra tài khoản bị khóa
        if (user.getStatus() != null && user.getStatus() == 0) {
            model.addAttribute("error", "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ hỗ trợ.");
            return "user/auth/login";
        }

        // Kiểm tra mật khẩu
        if (!passwordEncoder.matches(password, user.getPassword())) {
            model.addAttribute("error", "Mật khẩu không chính xác.");
            return "user/auth/login";
        }

        // Lưu user vào session
        session.setAttribute("currentUser", user);

        // Merge giỏ hàng session (nếu có) vào giỏ DB của user
        if (user.getRole() == null || user.getRole() != 1) {
            cartController.mergeSessionCartToDb(user, session);
        }

        // Phân luồng: role=1 → admin, role=0 → user
        if (user.getRole() != null && user.getRole() == 1) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/";
    }

    // ===================== REGISTER =====================

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        if (session.getAttribute("currentUser") != null) {
            return "redirect:/";
        }
        return "user/auth/register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String name,
                             @RequestParam String email,
                             @RequestParam String password,
                             @RequestParam(required = false) String confirmPassword,
                             Model model) {

        // Kiểm tra email đã tồn tại
        if (userRepository.existsByEmail(email)) {
            model.addAttribute("error", "Email này đã được đăng ký. Vui lòng dùng email khác.");
            return "user/auth/register";
        }

        // Kiểm tra mật khẩu khớp
        if (confirmPassword != null && !password.equals(confirmPassword)) {
            model.addAttribute("error", "Mật khẩu xác nhận không khớp.");
            return "user/auth/register";
        }

        // Tạo user mới
        User newUser = new User();
        newUser.setName(name);
        newUser.setEmail(email);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setRole(0);       // 0 = khách hàng thường
        newUser.setStatus(1);     // 1 = hoạt động
        newUser.setCreatedAt(LocalDateTime.now());
        newUser.setUpdatedAt(LocalDateTime.now());

        userRepository.save(newUser);

        return "redirect:/login?success";
    }

    // ===================== LOGOUT =====================

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logoutGet(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
