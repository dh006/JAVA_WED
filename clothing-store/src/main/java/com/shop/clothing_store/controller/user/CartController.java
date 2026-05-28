package com.shop.clothing_store.controller.user;

import com.shop.clothing_store.model.Product;
import com.shop.clothing_store.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class CartController {

    @Autowired
    private ProductRepository productRepository;

    // ===== Model đơn giản cho CartItem trong session =====
    public static class CartItem {
        private Integer id;          // product id
        private String productName;
        private String productImage;
        private Double price;
        private Integer quantity;

        public CartItem(Integer id, String name, String image, Double price, Integer qty) {
            this.id = id;
            this.productName = name;
            this.productImage = image;
            this.price = price;
            this.quantity = qty;
        }

        public Integer getId() { return id; }
        public String getProductName() { return productName; }
        public String getProductImage() { return productImage; }
        public Double getPrice() { return price; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public Double getTotalPrice() { return price * quantity; }
    }

    // ===================== XEM GIỎ HÀNG =====================
    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        List<CartItem> cart = getCart(session);
        double total = cart.stream().mapToDouble(CartItem::getTotalPrice).sum();

        model.addAttribute("cartItems", cart);
        model.addAttribute("totalPrice", total);
        model.addAttribute("activePage", "cart");
        return "user/cart/cart";
    }

    // ===================== THÊM VÀO GIỎ =====================
    @GetMapping("/cart/add/{id}")
    public String addToCart(@PathVariable Integer id,
                            @RequestParam(defaultValue = "1") Integer qty,
                            HttpSession session) {
        Product product = productRepository.findById(id).orElse(null);
        if (product == null) return "redirect:/shop";

        List<CartItem> cart = getCart(session);
        double price = product.getPricePromotion() != null
                ? product.getPricePromotion()
                : (product.getPriceSell() != null ? product.getPriceSell() : 0.0);

        // Nếu đã có trong giỏ thì tăng số lượng
        boolean found = false;
        for (CartItem item : cart) {
            if (item.getId().equals(id)) {
                item.setQuantity(item.getQuantity() + qty);
                found = true;
                break;
            }
        }
        if (!found) {
            String thumb = product.getThumbnail();
            String image = "";
            if (thumb != null && !thumb.isBlank()) {
                image = thumb.startsWith("http") ? thumb
                      : (thumb.startsWith("/") ? thumb : "/" + thumb);
            }
            cart.add(new CartItem(id, product.getName(), image, price, qty));
        }

        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    // ===================== CẬP NHẬT SỐ LƯỢNG =====================
    @GetMapping("/cart/update")
    public String updateCart(@RequestParam Integer id,
                             @RequestParam Integer qty,
                             HttpSession session) {
        List<CartItem> cart = getCart(session);
        if (qty <= 0) {
            cart.removeIf(item -> item.getId().equals(id));
        } else {
            for (CartItem item : cart) {
                if (item.getId().equals(id)) {
                    item.setQuantity(qty);
                    break;
                }
            }
        }
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    // ===================== XÓA KHỎI GIỎ =====================
    @GetMapping("/cart/remove/{id}")
    public String removeFromCart(@PathVariable Integer id, HttpSession session) {
        List<CartItem> cart = getCart(session);
        cart.removeIf(item -> item.getId().equals(id));
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    // ===================== HELPER =====================
    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("cart", cart);
        }
        return cart;
    }

    // ===================== CHECKOUT =====================
    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        List<CartItem> cart = getCart(session);
        if (cart.isEmpty()) return "redirect:/cart";

        double total = cart.stream().mapToDouble(CartItem::getTotalPrice).sum();
        model.addAttribute("cartItems", cart);
        model.addAttribute("totalPrice", total);
        model.addAttribute("activePage", "cart");
        return "user/cart/checkout";
    }
}
