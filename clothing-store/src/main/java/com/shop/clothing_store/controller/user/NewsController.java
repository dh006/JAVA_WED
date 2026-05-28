package com.shop.clothing_store.controller.user;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class NewsController {

    @GetMapping("/news-list")
    public String newsList(Model model) {
        model.addAttribute("activePage", "news");
        return "user/news/news-list";
    }

    @GetMapping("/news-detail")
    public String newsDetail(Model model) {
        model.addAttribute("activePage", "news");
        return "user/news/news-detail";
    }
}
