package com.shop.clothing_store.controller.admin;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.shop.clothing_store.model.Order;
import com.shop.clothing_store.service.OrderService;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        model.addAttribute("activePage", "orders");
        return "admin/orders/list";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable Integer id, Model model) {
        Order order = orderService.getOrderById(id).orElse(null);
        if (order == null) return "redirect:/admin/orders";
        model.addAttribute("order", order);
        return "admin/orders/detail";
    }

    @PostMapping("/update/{id}")
    public String updateStatus(@PathVariable Integer id, @RequestParam Integer status) {
        orderService.getOrderById(id).ifPresent(order -> {
            order.setStatus(status);
            orderService.saveOrder(order);
        });
        return "redirect:/admin/orders/" + id;
    }
}