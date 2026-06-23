package com.shop.clothing_store.controller.admin;

import com.shop.clothing_store.model.Product;
import com.shop.clothing_store.model.Order;
import com.shop.clothing_store.repository.OrderRepository;
import com.shop.clothing_store.repository.ProductRepository;
import com.shop.clothing_store.repository.UserRepository;
import com.shop.clothing_store.service.OrderService;
import com.shop.clothing_store.service.UserService;
import com.shop.clothing_store.service.ActivityLogService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/dashboard")
public class DashboardAdminController {

    private final OrderService orderService;
    private final UserService userService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ActivityLogService logService;

    public DashboardAdminController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping
    public String dashboard(Model model) {
        try {
            // A. Tình hình kinh doanh
            BigDecimal totalSales = orderService.getTotalRevenue();
            model.addAttribute("totalSales", totalSales);
            model.addAttribute("activeOrders", orderService.countByStatus(0) + orderService.countByStatus(1) + orderService.countByStatus(2)); // Pending, Processing, Shipping
            model.addAttribute("newCustomers", userService.countNewUsersLastMonth());
            
            // B. Đơn hàng và User
            model.addAttribute("totalOrders", orderRepository.count());
            model.addAttribute("totalUsers", userRepository.count());
            model.addAttribute("recentOrders", orderService.getLatestOrders(5));

            // C. Sản phẩm đang hoạt động
            List<Product> allProducts = productRepository.findAllOptimized().stream()
                    .filter(p -> p.getDeleted() == null || !p.getDeleted())
                    .collect(Collectors.toList());
            model.addAttribute("totalProducts", allProducts.size());

            // D. Cảnh báo hết hàng (Stock <= 5)
            List<Product> lowStockProducts = allProducts.stream()
                    .filter(p -> p.getTotalStock() <= 5)
                    .collect(Collectors.toList());
            model.addAttribute("lowStockCount", lowStockProducts.size());
            model.addAttribute("lowStockProducts", lowStockProducts);

            // E. Top sản phẩm bán chạy
            List<Object[]> topProductsRaw = orderRepository.topSellingProducts(PageRequest.of(0, 5));
            model.addAttribute("topProducts", topProductsRaw);

            // F. Top khách hàng thân thiết
            List<Object[]> topCustomersRaw = orderRepository.topCustomers(PageRequest.of(0, 5));
            model.addAttribute("topCustomers", topCustomersRaw);

            // G. Dữ liệu biểu đồ doanh thu theo tháng (12 tháng năm nay)
            int currentYear = LocalDate.now().getYear();
            List<Object[]> monthlyRaw = orderRepository.revenueByMonth(currentYear);
            double[] monthlyRevenue = new double[12];
            for (Object[] row : monthlyRaw) {
                int month = ((Number) row[0]).intValue();
                double revenue = ((Number) row[1]).doubleValue();
                if (month >= 1 && month <= 12) {
                    monthlyRevenue[month - 1] = revenue;
                }
            }
            model.addAttribute("monthlyRevenueData", monthlyRevenue);

            // H. Dữ liệu biểu đồ doanh thu theo ngày (30 ngày gần nhất)
            LocalDateTime thirtyDaysAgo = LocalDate.now().minusDays(30).atStartOfDay();
            List<Object[]> dailyRaw = orderRepository.revenueByDay(thirtyDaysAgo);
            List<String> dailyLabels = new ArrayList<>();
            List<Double> dailyData = new ArrayList<>();
            for (Object[] row : dailyRaw) {
                dailyLabels.add(row[0].toString());
                dailyData.add(((Number) row[1]).doubleValue());
            }
            model.addAttribute("dailyLabels", dailyLabels);
            model.addAttribute("dailyRevenueData", dailyData);

        } catch (Exception e) {
            model.addAttribute("totalSales", BigDecimal.ZERO);
            model.addAttribute("activeOrders", 0);
            model.addAttribute("newCustomers", 0);
            model.addAttribute("totalOrders", 0);
            model.addAttribute("totalUsers", 0);
            model.addAttribute("totalProducts", 0);
            model.addAttribute("lowStockCount", 0);
            model.addAttribute("recentOrders", null);
            model.addAttribute("topProducts", null);
            model.addAttribute("topCustomers", null);
            model.addAttribute("monthlyRevenueData", new double[12]);
            model.addAttribute("dailyLabels", new ArrayList<>());
            model.addAttribute("dailyRevenueData", new ArrayList<>());
            System.out.println("Dashboard Admin Controller Error: " + e.getMessage());
            e.printStackTrace();
        }

        model.addAttribute("activePage", "dashboard");
        return "admin/dashboard/index";
    }
}