package com.shop.clothing_store.controller.user;

import com.shop.clothing_store.model.Product;
import com.shop.clothing_store.model.User;
import com.shop.clothing_store.model.Wishlist;
import com.shop.clothing_store.repository.ProductRepository;
import com.shop.clothing_store.repository.WishlistRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class WishlistController {

    @Autowired
    private WishlistRepository wishlistRepository;

    @Autowired
    private ProductRepository productRepository;

    // ===================== XEM WISHLIST =====================
    @GetMapping("/wishlist")
    public String wishlist(HttpSession session, Model model) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        model.addAttribute("wishlistItems", wishlistRepository.findByUserId(user.getId()));
        model.addAttribute("activePage", "wishlist");
        return "user/wishlist/wishlist";
    }

    // ===================== THÊM VÀO WISHLIST =====================
    @GetMapping("/wishlist/add/{id}")
    public String addToWishlist(@PathVariable Integer id, HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        Product product = productRepository.findById(id).orElse(null);
        if (product == null) return "redirect:/shop";

        // Tránh thêm trùng
        Wishlist existing = wishlistRepository.findByUserIdAndProductId(user.getId(), id);
        if (existing == null) {
            Wishlist wishlist = new Wishlist();
            wishlist.setUser(user);
            wishlist.setProduct(product);
            wishlistRepository.save(wishlist);
        }

        // Quay lại trang trước hoặc về shop
        return "redirect:/wishlist";
    }

    // ===================== XÓA KHỎI WISHLIST =====================
    @GetMapping("/wishlist/remove/{id}")
    public String removeFromWishlist(@PathVariable Integer id, HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) return "redirect:/login";

        wishlistRepository.deleteByUserIdAndProductId(user.getId(), id);
        return "redirect:/wishlist";
    }
}
