package com.shop.clothing_store.controller.user;

import com.shop.clothing_store.model.Product;
import com.shop.clothing_store.model.ProductImage;
import com.shop.clothing_store.model.User;
import com.shop.clothing_store.repository.BrandRepository;
import com.shop.clothing_store.repository.CategoryRepository;
import com.shop.clothing_store.repository.OrderRepository;
import com.shop.clothing_store.repository.ProductImageRepository;
import com.shop.clothing_store.repository.ProductRepository;
import com.shop.clothing_store.repository.ReviewRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Controller
public class ShopController {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductImageRepository productImageRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BrandRepository brandRepository;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private OrderRepository orderRepository;

    private static final int PAGE_SIZE = 30;

    // ===================== DANH SÁCH SẢN PHẨM =====================
    @GetMapping("/shop")
    public String shopList(@RequestParam(required = false) Integer category,
                           @RequestParam(required = false) Integer brand,
                           @RequestParam(required = false) String keyword,
                           @RequestParam(defaultValue = "0") int page,
                           Model model) {

        Pageable pageable = PageRequest.of(page, PAGE_SIZE);
        Page<Product> productPage;

        if (keyword != null && !keyword.isBlank()) {
            productPage = productRepository.findByNameContainingIgnoreCase(keyword, pageable);
        } else if (category != null) {
            productPage = productRepository.findByCategoryIdAndStatus(category, 1, pageable);
        } else if (brand != null) {
            productPage = productRepository.findByBrandIdAndStatus(brand, 1, pageable);
        } else {
            productPage = productRepository.findByStatus(1, pageable);
        }

        model.addAttribute("productPage", productPage);
        model.addAttribute("products", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("totalItems", productPage.getTotalElements());
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("brands", brandRepository.findAll());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedBrand", brand);
        model.addAttribute("activePage", "shop");
        return "user/shop/list";
    }

    // ===================== CHI TIẾT SẢN PHẨM =====================
    @GetMapping("/shop/detail/{id}")
    public String productDetail(@PathVariable Integer id, Model model, HttpSession session) {
        // Query 1: attributes + category + brand
        Product product = productRepository.findByIdWithImages(id).orElse(null);
        if (product == null) return "redirect:/shop";

        // Query 2: productImages — load trực tiếp từ repo, tránh Hibernate session conflict
        List<ProductImage> images = productImageRepository.findByProductId(id);
        product.setProductImages(images);

        // Sản phẩm liên quan (cùng danh mục)
        List<Product> related = java.util.Collections.emptyList();
        if (product.getCategory() != null) {
            related = productRepository.findByCategoryIdAndStatus(
                product.getCategory().getId(), 1);
            related.removeIf(p -> p.getId().equals(id));
            if (related.size() > 4) related = related.subList(0, 4);
        }

        model.addAttribute("product", product);
        model.addAttribute("relatedProducts", related);
        model.addAttribute("reviews", reviewRepository.findByProductIdAndStatusOrderByCreatedAtDesc(id, 1));

        // Danh sách màu unique (giữ thứ tự xuất hiện đầu tiên)
        // Xử lý cả trường hợp color lưu dạng "Trắng, Be, Đen" (chuỗi nhiều màu)
        Set<String> colorSet = new LinkedHashSet<>();
        if (product.getAttributes() != null) {
            product.getAttributes().forEach(a -> {
                if (a.getColor() != null && !a.getColor().isBlank()) {
                    for (String c : a.getColor().split("[,/]")) {
                        String trimmed = c.trim();
                        if (!trimmed.isEmpty()) colorSet.add(trimmed);
                    }
                }
            });
        }
        model.addAttribute("uniqueColors", new ArrayList<>(colorSet));

        // Expand attributes: mỗi (color, size) thành 1 entry riêng để JS lọc đúng
        // Dùng Map để truyền vào template dưới dạng list of maps
        List<java.util.Map<String, Object>> expandedAttrs = new java.util.ArrayList<>();
        if (product.getAttributes() != null) {
            for (com.shop.clothing_store.model.ProductAttribute a : product.getAttributes()) {
                String[] colors = a.getColor() != null ? a.getColor().split("[,/]") : new String[]{""};
                String[] sizes  = a.getSize()  != null ? a.getSize().split("[,/]")  : new String[]{""};
                // imageVariant có thể chứa nhiều URL cách nhau bằng |
                String imagesRaw = a.getImageVariant() != null ? a.getImageVariant() : "";
                for (String c : colors) {
                    for (String s : sizes) {
                        java.util.Map<String, Object> entry = new java.util.LinkedHashMap<>();
                        entry.put("color", c.trim());
                        entry.put("size",  s.trim());
                        entry.put("stock", a.getStockQuantity() != null ? a.getStockQuantity() : 0);
                        entry.put("attrId", a.getId());
                        entry.put("hoverImg", imagesRaw);  // giữ nguyên chuỗi |, JS sẽ split
                        expandedAttrs.add(entry);
                    }
                }
            }
        }
        model.addAttribute("expandedAttrs", expandedAttrs);

        // colorImages: map màu → danh sách URL ảnh (split theo |)
        java.util.Map<String, List<String>> colorImages = new java.util.LinkedHashMap<>();
        for (String color : new ArrayList<>(colorSet)) {
            // Tìm attr đầu tiên có màu này
            if (product.getAttributes() != null) {
                for (com.shop.clothing_store.model.ProductAttribute a : product.getAttributes()) {
                    if (a.getColor() == null) continue;
                    boolean hasColor = false;
                    for (String c : a.getColor().split("[,/]")) {
                        if (c.trim().equalsIgnoreCase(color)) { hasColor = true; break; }
                    }
                    if (hasColor && a.getImageVariant() != null && !a.getImageVariant().isBlank()) {
                        List<String> urls = new java.util.ArrayList<>();
                        for (String u : a.getImageVariant().split("\\|")) {
                            String trimmed = u.trim();
                            if (!trimmed.isEmpty()) {
                                urls.add(trimmed.startsWith("http") || trimmed.startsWith("/") ? trimmed : "/" + trimmed);
                            }
                        }
                        if (!urls.isEmpty()) { colorImages.put(color, urls); break; }
                    }
                }
            }
        }
        model.addAttribute("colorImages", colorImages);

        // canReview: đã đăng nhập + đã mua thành công + chưa đánh giá (hoặc được cập nhật)
        User currentUser = (User) session.getAttribute("currentUser");
        boolean canReview = false;
        boolean alreadyReviewed = false;
        if (currentUser != null) {
            canReview = orderRepository.hasPurchasedProduct(id, currentUser.getId());
            alreadyReviewed = reviewRepository.existsByProductIdAndUserId(id, currentUser.getId());
        }
        model.addAttribute("canReview", canReview);
        model.addAttribute("alreadyReviewed", alreadyReviewed);

        model.addAttribute("activePage", "shop");
        return "user/shop/detail";
    }

    // ===================== SALE =====================
    @GetMapping("/sale")
    public String sale(Model model) {
        model.addAttribute("products", productRepository.findSaleProducts());
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("activePage", "sale");
        return "user/shop/sale";
    }

    // ===================== TÌM KIẾM =====================
    @GetMapping("/search")
    public String search(@RequestParam(required = false) String keyword, Model model) {
        List<Product> products = java.util.Collections.emptyList();
        if (keyword != null && !keyword.isBlank()) {
            products = productRepository.findByNameContainingIgnoreCase(keyword);
        }
        model.addAttribute("products", products);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("brands", brandRepository.findAll());
        model.addAttribute("activePage", "shop");
        return "user/shop/search";
    }
}
