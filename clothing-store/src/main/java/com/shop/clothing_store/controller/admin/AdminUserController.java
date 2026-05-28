package com.shop.clothing_store.controller.admin;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.shop.clothing_store.model.User;
import com.shop.clothing_store.repository.UserRepository;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private UserRepository userRepository;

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

        return "admin/users/show";
    }

    // khóa user
    @GetMapping("/lock/{id}")
    public String lock(@PathVariable Integer id) {

        User user = userRepository.findById(id).orElse(null);

        if (user != null) {
            user.setStatus(0);
            userRepository.save(user);
        }

        return "redirect:/admin/users";
    }

    // mở khóa user
    @GetMapping("/unlock/{id}")
    public String unlock(@PathVariable Integer id) {

        User user = userRepository.findById(id).orElse(null);

        if (user != null) {
            user.setStatus(1);
            userRepository.save(user);
        }

        return "redirect:/admin/users";
    }
}