package com.shop.clothing_store.controller.admin;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.shop.clothing_store.model.User;
import com.shop.clothing_store.repository.UserRepository;
import com.shop.clothing_store.service.ActivityLogService;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ActivityLogService logService;

    // danh sách user
    @GetMapping
    public String index(Model model) {
        List<User> users = userRepository.findAll();
        model.addAttribute("users", users);
        model.addAttribute("activePage", "users");
        return "admin/users/list";
    }

    // xem user
    @GetMapping("/{id}")
    public String show(@PathVariable Integer id, Model model) {
        User user = userRepository.findById(id).orElse(null);
        model.addAttribute("user", user);
        model.addAttribute("activePage", "users");
        return "admin/users/show";
    }

    // khóa user
    @GetMapping("/lock/{id}")
    public String lock(@PathVariable Integer id, HttpSession session) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            user.setStatus(0);
            userRepository.save(user);
            logService.log(session, "LOCK_USER", "Đã khóa tài khoản của: " + user.getName() + " (" + user.getEmail() + ")");
        }
        return "redirect:/admin/users?success";
    }

    // mở khóa user
    @GetMapping("/unlock/{id}")
    public String unlock(@PathVariable Integer id, HttpSession session) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            user.setStatus(1);
            userRepository.save(user);
            logService.log(session, "UNLOCK_USER", "Đã mở khóa tài khoản của: " + user.getName() + " (" + user.getEmail() + ")");
        }
        return "redirect:/admin/users?success";
    }

    // đổi phân quyền
    @PostMapping("/change-role/{id}")
    public String changeRole(@PathVariable Integer id, @RequestParam Integer role, HttpSession session) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            Integer oldRole = user.getRole();
            user.setRole(role);
            userRepository.save(user);
            logService.log(session, "CHANGE_ROLE", "Đã đổi quyền của: " + user.getName() + " từ " + oldRole + " thành " + role);
        }
        return "redirect:/admin/users?success";
    }
}