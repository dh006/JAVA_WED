package com.shop.clothing_store.controller.admin;

import com.shop.clothing_store.service.OrderService;
import com.shop.clothing_store.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/dashboard")
public class DashboardAdminController {

    private final OrderService orderService;
    private final UserService userService;

    public DashboardAdminController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping
    public String dashboard(Model model) {
        try {
            model.addAttribute("totalSales", orderService.getTotalRevenue());
            model.addAttribute("activeOrders", orderService.countByStatus(1)); // 1 = đang xử lý
            model.addAttribute("newCustomers", userService.countNewUsersLastMonth());
            model.addAttribute("recentOrders", orderService.getLatestOrders(5));
        } catch (Exception e) {
            // tránh crash nếu service lỗi
            model.addAttribute("totalSales", 0);
            model.addAttribute("activeOrders", 0);
            model.addAttribute("newCustomers", 0);
            model.addAttribute("recentOrders", null);
            System.out.println("Dashboard error: " + e.getMessage());
        }

        model.addAttribute("activePage", "dashboard");
        return "admin/dashboard/index";
    }
}