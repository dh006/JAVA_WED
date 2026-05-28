package com.shop.clothing_store.controller.user;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("activePage", "about");
        return "user/pages/about";
    }

    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("activePage", "contact");
        return "user/pages/contact";
    }

    @GetMapping("/policy")
    public String policy(Model model) {
        model.addAttribute("activePage", "policy");
        return "user/pages/policy";
    }

    // Các route footer
    @GetMapping("/shipping")
    public String shipping() { return "redirect:/policy"; }

    @GetMapping("/returns")
    public String returns() { return "redirect:/policy"; }

    @GetMapping("/privacy")
    public String privacy() { return "redirect:/policy"; }

    @GetMapping("/terms")
    public String terms() { return "redirect:/policy"; }
}
