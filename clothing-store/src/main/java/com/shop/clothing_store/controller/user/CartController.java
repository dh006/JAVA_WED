package com.shop.clothing_store.controller.user;

import com.shop.clothing_store.model.Cart;
import com.shop.clothing_store.model.CartItem;
import com.shop.clothing_store.model.Coupon;
import com.shop.clothing_store.model.Order;
import com.shop.clothing_store.model.OrderItem;
import com.shop.clothing_store.model.Product;
import com.shop.clothing_store.model.User;
import com.shop.clothing_store.repository.CartItemRepository;
import com.shop.clothing_store.repository.CartRepository;
import com.shop.clothing_store.repository.CouponRepository;
import com.shop.clothing_store.repository.OrderRepository;
import com.shop.clothing_store.repository.ProductRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
public class CartController {

    private static final double FREE_SHIP_THRESHOLD = 200_000;
    private static final double DEFAULT_SHIP_FEE    = 30_000;

    @Autowired private ProductRepository  productRepository;
    @Autowired private OrderRepository    orderRepository;
    @Autowired private CouponRepository   couponRepository;
    @Autowired private CartRepository     cartRepository;
    @Autowired private CartItemRepository cartItemRepository;

    // =========================================================
    // DTO: CheckoutForm
    // =========================================================
    public static class CheckoutForm {
        private String fullname, phone, email, address, note, couponCode;
        private String paymentMethod = "COD";

        public String getFullname()    { return fullname; }
        public void setFullname(String v) { fullname = v; }
        public String getPhone()       { return phone; }
        public void setPhone(String v) { phone = v; }
        public String getEmail()       { return email; }
        public void setEmail(String v) { email = v; }
        public String getAddress()     { return address; }
        public void setAddress(String v) { address = v; }
        public String getNote()        { return note; }
        public void setNote(String v)  { note = v; }
        public String getCouponCode()  { return couponCode; }
        public void setCouponCode(String v) { couponCode = v; }
        public String getPaymentMethod()    { return paymentMethod; }
        public void setPaymentMethod(String v) { paymentMethod = v; }
    }

    // =========================================================
    // DTO: CartItemView (dùng cho template, chung cho cả session + DB)
    // =========================================================
    public static class CartItemView {
        private Integer productId;
        private String  productName;
        private String  productImage;
        private Double  price;
        private Integer quantity;
        private String  color;
        private String  size;
        // id của CartItem DB (null nếu từ session)
        private Integer dbItemId;

        public CartItemView() {}

        public Integer getProductId()     { return productId; }
        public void setProductId(Integer v){ productId = v; }
        public String getProductName()    { return productName; }
        public void setProductName(String v){ productName = v; }
        public String getProductImage()   { return productImage; }
        public void setProductImage(String v){ productImage = v; }
        public Double getPrice()          { return price; }
        public void setPrice(Double v)    { price = v; }
        public Integer getQuantity()      { return quantity; }
        public void setQuantity(Integer v){ quantity = v; }
        public String getColor()          { return color; }
        public void setColor(String v)    { color = v; }
        public String getSize()           { return size; }
        public void setSize(String v)     { size = v; }
        public Integer getDbItemId()      { return dbItemId; }
        public void setDbItemId(Integer v){ dbItemId = v; }

        /** Key duy nhat phan biet bien the */
        public String getVariantKey() {
            return productId + "_" + (color != null ? color : "") + "_" + (size != null ? size : "");
        }

        public Double getTotalPrice() {
            if (price == null || quantity == null) return 0.0;
            return price * quantity;
        }

        /** Backward compat: template dung item.id → tra ve dbItemId hoac productId */
        public Integer getId() {
            return dbItemId != null ? dbItemId : productId;
        }
    }

    // =========================================================
    // SESSION CART (khi chua dang nhap)
    // =========================================================
    public static class SessionCartItem {
        private Integer id;
        private String  productName, productImage;
        private Double  price;
        private Integer quantity;
        private String  color, size;

        public SessionCartItem() {}
        public SessionCartItem(Integer id, String name, String image, Double price, Integer qty, String color, String size) {
            this.id = id; this.productName = name; this.productImage = image;
            this.price = price; this.quantity = qty; this.color = color; this.size = size;
        }

        public Integer getId()           { return id; }
        public String  getProductName()  { return productName; }
        public String  getProductImage() { return productImage; }
        public Double  getPrice()        { return price; }
        public Integer getQuantity()     { return quantity; }
        public void    setQuantity(Integer q) { this.quantity = q; }
        public String  getColor()        { return color; }
        public String  getSize()         { return size; }
        public Double  getTotalPrice()   { return price * quantity; }
        public String  getVariantKey()   {
            return id + "_" + (color != null ? color : "") + "_" + (size != null ? size : "");
        }
    }

    // =========================================================
    // XEM GIO HANG
    // =========================================================
    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        User user = currentUser(session);
        List<CartItemView> views;

        if (user != null) {
            views = loadDbCartViews(user);
        } else {
            views = sessionToViews(getSessionCart(session));
        }

        double subTotal   = views.stream().mapToDouble(CartItemView::getTotalPrice).sum();
        double discount   = calcDiscount(session, subTotal);
        double afterDisc  = Math.max(0, subTotal - discount);
        double shipFee    = afterDisc >= FREE_SHIP_THRESHOLD ? 0 : DEFAULT_SHIP_FEE;
        double grandTotal = afterDisc + shipFee;

        model.addAttribute("cartItems",         views);
        model.addAttribute("totalPrice",        subTotal);
        model.addAttribute("discount",          discount);
        model.addAttribute("shipFee",           shipFee);
        model.addAttribute("grandTotal",        grandTotal);
        model.addAttribute("freeShipThreshold", FREE_SHIP_THRESHOLD);
        model.addAttribute("appliedCoupon",     session.getAttribute("appliedCoupon"));
        model.addAttribute("couponError",       session.getAttribute("couponError"));
        session.removeAttribute("couponError");
        model.addAttribute("activePage", "cart");
        return "user/cart/cart";
    }

    // =========================================================
    // THEM VAO GIO (GET)
    // =========================================================
    @GetMapping("/cart/add/{id}")
    public String addGet(@PathVariable Integer id,
                         @RequestParam(defaultValue = "1") Integer qty,
                         @RequestParam(required = false) String color,
                         @RequestParam(required = false) String size,
                         HttpSession session) {
        return doAdd(id, qty, color, size, session);
    }

    // =========================================================
    // THEM VAO GIO (POST)
    // =========================================================
    @PostMapping("/cart/add/{id}")
    public String addPost(@PathVariable Integer id,
                          @RequestParam(defaultValue = "1") Integer qty,
                          @RequestParam(required = false) String color,
                          @RequestParam(required = false) String size,
                          HttpSession session) {
        return doAdd(id, qty, color, size, session);
    }

    private String doAdd(Integer productId, Integer qty, String color, String size, HttpSession session) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) return "redirect:/shop";

        double price = (product.getPricePromotion() != null && product.getPricePromotion() > 0)
                ? product.getPricePromotion()
                : (product.getPriceSell() != null ? product.getPriceSell() : 0.0);

        String thumb = product.getThumbnail();
        String image = (thumb != null && !thumb.isBlank())
                ? (thumb.startsWith("http") ? thumb : (thumb.startsWith("/") ? thumb : "/" + thumb))
                : "";

        String cleanColor = color != null ? color.trim() : null;
        String cleanSize  = size  != null ? size.trim()  : null;

        User user = currentUser(session);
        if (user != null) {
            // --- DB cart ---
            Cart cart = getOrCreateDbCart(user);
            String variantKey = productId + "_" + (cleanColor != null ? cleanColor : "") + "_" + (cleanSize != null ? cleanSize : "");

            List<CartItem> cartItems = cart.getItems() != null ? cart.getItems() : new ArrayList<>();
            CartItem existing = null;
            for (CartItem ci : cartItems) {
                String k = ci.getProduct().getId() + "_" + (ci.getColor() != null ? ci.getColor() : "") + "_" + (ci.getSize() != null ? ci.getSize() : "");
                if (k.equals(variantKey)) { existing = ci; break; }
            }
            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + qty);
                cartItemRepository.save(existing);
            } else {
                CartItem newItem = new CartItem();
                newItem.setCart(cart);
                newItem.setProduct(product);
                newItem.setQuantity(qty);
                newItem.setColor(cleanColor);
                newItem.setSize(cleanSize);
                cartItemRepository.save(newItem);
            }
            updateCartTimestamp(cart);
        } else {
            // --- Session cart ---
            List<SessionCartItem> cart = getSessionCart(session);
            String variantKey = productId + "_" + (cleanColor != null ? cleanColor : "") + "_" + (cleanSize != null ? cleanSize : "");
            boolean found = false;
            for (SessionCartItem item : cart) {
                if (item.getVariantKey().equals(variantKey)) {
                    item.setQuantity(item.getQuantity() + qty);
                    found = true; break;
                }
            }
            if (!found) cart.add(new SessionCartItem(productId, product.getName(), image, price, qty, cleanColor, cleanSize));
            session.setAttribute("sessionCart", cart);
        }
        return "redirect:/cart";
    }

    // =========================================================
    // CAP NHAT SO LUONG
    // =========================================================
    @GetMapping("/cart/update")
    public String updateCart(@RequestParam Integer id,
                             @RequestParam Integer qty,
                             @RequestParam(required = false) String variantKey,
                             HttpSession session) {
        User user = currentUser(session);
        if (user != null) {
            // id = dbItemId
            if (qty <= 0) {
                cartItemRepository.deleteById(id);
            } else {
                cartItemRepository.findById(id).ifPresent(ci -> {
                    ci.setQuantity(qty);
                    cartItemRepository.save(ci);
                });
            }
        } else {
            List<SessionCartItem> cart = getSessionCart(session);
            if (qty <= 0) {
                if (variantKey != null) cart.removeIf(i -> i.getVariantKey().equals(variantKey));
                else cart.removeIf(i -> i.getId().equals(id));
            } else {
                for (SessionCartItem item : cart) {
                    boolean match = variantKey != null ? item.getVariantKey().equals(variantKey) : item.getId().equals(id);
                    if (match) { item.setQuantity(qty); break; }
                }
            }
            session.setAttribute("sessionCart", cart);
        }
        return "redirect:/cart";
    }

    // =========================================================
    // XOA KHOI GIO
    // =========================================================
    @GetMapping("/cart/remove/{id}")
    public String removeFromCart(@PathVariable Integer id,
                                 @RequestParam(required = false) String variantKey,
                                 HttpSession session) {
        User user = currentUser(session);
        if (user != null) {
            cartItemRepository.deleteById(id);
        } else {
            List<SessionCartItem> cart = getSessionCart(session);
            if (variantKey != null) cart.removeIf(i -> i.getVariantKey().equals(variantKey));
            else cart.removeIf(i -> i.getId().equals(id));
            session.setAttribute("sessionCart", cart);
        }
        return "redirect:/cart";
    }

    // =========================================================
    // AP DUNG MA GIAM GIA
    // =========================================================
    @PostMapping("/cart/apply-coupon")
    public String applyCoupon(@RequestParam("couponCode") String code, HttpSession session) {
        code = (code == null) ? "" : code.trim();
        if (code.isEmpty()) { session.removeAttribute("appliedCoupon"); return "redirect:/cart"; }

        User user = currentUser(session);
        double subTotal;
        if (user != null) {
            subTotal = loadDbCartViews(user).stream().mapToDouble(CartItemView::getTotalPrice).sum();
        } else {
            subTotal = getSessionCart(session).stream().mapToDouble(SessionCartItem::getTotalPrice).sum();
        }

        LocalDateTime now = LocalDateTime.now();
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code).orElse(null);
        if (coupon == null || coupon.getStatus() == null || coupon.getStatus() != 1) {
            session.setAttribute("couponError", "Ma giam gia khong hop le.");
            return "redirect:/cart";
        }
        if (coupon.getStartDate() != null && now.isBefore(coupon.getStartDate())) {
            session.setAttribute("couponError", "Ma chua den thoi gian su dung.");
            return "redirect:/cart";
        }
        if (coupon.getEndDate() != null && now.isAfter(coupon.getEndDate())) {
            session.setAttribute("couponError", "Ma da het han.");
            return "redirect:/cart";
        }
        if (coupon.getQuantity() != null && coupon.getQuantity() <= 0) {
            session.setAttribute("couponError", "Ma da het luot su dung.");
            return "redirect:/cart";
        }
        if (coupon.getMinOrderValue() != null && subTotal < coupon.getMinOrderValue()) {
            session.setAttribute("couponError",
                "Don hang toi thieu " + String.format("%,.0f", coupon.getMinOrderValue()) + " d.");
            return "redirect:/cart";
        }
        session.setAttribute("appliedCoupon", coupon);
        return "redirect:/cart";
    }

    @GetMapping("/cart/remove-coupon")
    public String removeCoupon(HttpSession session) {
        session.removeAttribute("appliedCoupon");
        return "redirect:/cart";
    }

    // =========================================================
    // CHECKOUT
    // =========================================================
    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        User user = currentUser(session);
        List<CartItemView> views = user != null ? loadDbCartViews(user) : sessionToViews(getSessionCart(session));
        if (views.isEmpty()) return "redirect:/cart";

        CheckoutForm form = new CheckoutForm();
        if (user != null) {
            form.setFullname(user.getName());
            form.setPhone(user.getPhone());
            form.setEmail(user.getEmail());
        }

        double sub    = views.stream().mapToDouble(CartItemView::getTotalPrice).sum();
        double disc   = calcDiscount(session, sub);
        double after  = Math.max(0, sub - disc);
        double ship   = after >= FREE_SHIP_THRESHOLD ? 0 : DEFAULT_SHIP_FEE;

        model.addAttribute("order",         form);
        model.addAttribute("cartItems",     views);
        model.addAttribute("totalPrice",    sub);
        model.addAttribute("discount",      disc);
        model.addAttribute("shipFee",       ship);
        model.addAttribute("grandTotal",    after + ship);
        model.addAttribute("appliedCoupon", session.getAttribute("appliedCoupon"));
        model.addAttribute("activePage",    "cart");
        return "user/cart/checkout";
    }

    // =========================================================
    // DAT HANG
    // =========================================================
    @PostMapping("/checkout/submit")
    public String submitOrder(@ModelAttribute("order") CheckoutForm form, HttpSession session) {
        User user = currentUser(session);
        List<CartItemView> views = user != null ? loadDbCartViews(user) : sessionToViews(getSessionCart(session));
        if (views.isEmpty()) return "redirect:/cart";

        BigDecimal subTotal = BigDecimal.ZERO;
        List<OrderItem> items = new ArrayList<>();
        for (CartItemView v : views) {
            OrderItem item = new OrderItem();
            String name = v.getProductName();
            if (v.getColor() != null && !v.getColor().isEmpty()) name += " - " + v.getColor();
            if (v.getSize()  != null && !v.getSize().isEmpty())  name += " / " + v.getSize();
            item.setProductName(name);
            BigDecimal price = BigDecimal.valueOf(v.getPrice());
            item.setPrice(price);
            item.setQuantity(v.getQuantity());
            productRepository.findById(v.getProductId()).ifPresent(item::setProduct);
            subTotal = subTotal.add(price.multiply(BigDecimal.valueOf(v.getQuantity())));
            items.add(item);
        }

        double disc  = calcDiscount(session, subTotal.doubleValue());
        double after = Math.max(0, subTotal.doubleValue() - disc);
        double ship  = after >= FREE_SHIP_THRESHOLD ? 0 : DEFAULT_SHIP_FEE;

        Coupon coupon = (Coupon) session.getAttribute("appliedCoupon");
        if (coupon != null && coupon.getQuantity() != null && coupon.getQuantity() > 0) {
            coupon.setQuantity(coupon.getQuantity() - 1);
            couponRepository.save(coupon);
        }

        Order order = new Order();
        order.setOrderCode("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setCustomerName(form.getFullname());
        order.setCustomerPhone(form.getPhone());
        order.setCustomerEmail(form.getEmail());
        order.setShippingAddress(form.getAddress());
        order.setPaymentMethod(form.getPaymentMethod());
        order.setNote(form.getNote());
        order.setStatus(1);
        order.setPaymentStatus(0);
        if (user != null) order.setUser(user);
        order.setTotalItemsPrice(subTotal);
        order.setDiscountAmount(BigDecimal.valueOf(disc).setScale(0, RoundingMode.HALF_UP));
        order.setShippingFee(BigDecimal.valueOf(ship).setScale(0, RoundingMode.HALF_UP));
        order.setGrandTotal(BigDecimal.valueOf(after + ship).setScale(0, RoundingMode.HALF_UP));
        for (OrderItem it : items) it.setOrder(order);
        order.setItems(items);
        orderRepository.save(order);

        // Xoa gio sau khi dat hang
        if (user != null) {
            Cart cart = cartRepository.findByUserId(user.getId()).orElse(null);
            if (cart != null) cartItemRepository.deleteByCartId(cart.getId());
        } else {
            session.removeAttribute("sessionCart");
        }
        session.removeAttribute("appliedCoupon");
        return "redirect:/order-success?code=" + order.getOrderCode();
    }

    @GetMapping("/order-success")
    public String orderSuccess(@RequestParam(required = false) String code, Model model) {
        model.addAttribute("orderCode", code);
        model.addAttribute("activePage", "cart");
        return "user/cart/order-success";
    }

    // =========================================================
    // MERGE SESSION CART -> DB CART (goi khi dang nhap)
    // =========================================================
    public void mergeSessionCartToDb(User user, HttpSession session) {
        List<SessionCartItem> sessionCart = getSessionCart(session);
        if (sessionCart.isEmpty()) return;

        Cart dbCart = getOrCreateDbCart(user);

        for (SessionCartItem si : sessionCart) {
            Product product = productRepository.findById(si.getId()).orElse(null);
            if (product == null) continue;

            String variantKey = si.getId() + "_" + (si.getColor() != null ? si.getColor() : "") + "_" + (si.getSize() != null ? si.getSize() : "");

            CartItem existing = null;
            List<CartItem> dbItems = dbCart.getItems() != null ? dbCart.getItems() : new ArrayList<>();
            for (CartItem ci : dbItems) {
                String k = ci.getProduct().getId() + "_" + (ci.getColor() != null ? ci.getColor() : "") + "_" + (ci.getSize() != null ? ci.getSize() : "");
                if (k.equals(variantKey)) { existing = ci; break; }
            }

            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + si.getQuantity());
                cartItemRepository.save(existing);
            } else {
                CartItem newItem = new CartItem();
                newItem.setCart(dbCart);
                newItem.setProduct(product);
                newItem.setQuantity(si.getQuantity());
                newItem.setColor(si.getColor());
                newItem.setSize(si.getSize());
                cartItemRepository.save(newItem);
            }
        }
        updateCartTimestamp(dbCart);
        session.removeAttribute("sessionCart");
    }

    // =========================================================
    // HELPERS
    // =========================================================
    private User currentUser(HttpSession session) {
        return (User) session.getAttribute("currentUser");
    }

    @SuppressWarnings("unchecked")
    private List<SessionCartItem> getSessionCart(HttpSession session) {
        List<SessionCartItem> cart = (List<SessionCartItem>) session.getAttribute("sessionCart");
        if (cart == null) { cart = new ArrayList<>(); session.setAttribute("sessionCart", cart); }
        return cart;
    }

    private Cart getOrCreateDbCart(User user) {
        return cartRepository.findByUserId(user.getId()).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(user);
            cart.setCreatedAt(LocalDateTime.now());
            cart.setUpdatedAt(LocalDateTime.now());
            return cartRepository.save(cart);
        });
    }

    private void updateCartTimestamp(Cart cart) {
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
    }

    /** Chuyen DB cart items -> CartItemView list */
    private List<CartItemView> loadDbCartViews(User user) {
        Cart cart = cartRepository.findByUserId(user.getId()).orElse(null);
        if (cart == null || cart.getItems() == null) return new ArrayList<>();

        List<CartItemView> views = new ArrayList<>();
        for (CartItem ci : cart.getItems()) {
            if (ci.getProduct() == null) continue;
            Product p = ci.getProduct();
            double price = (p.getPricePromotion() != null && p.getPricePromotion() > 0)
                    ? p.getPricePromotion()
                    : (p.getPriceSell() != null ? p.getPriceSell() : 0.0);
            String thumb = p.getThumbnail();
            String image = (thumb != null && !thumb.isBlank())
                    ? (thumb.startsWith("http") ? thumb : (thumb.startsWith("/") ? thumb : "/" + thumb))
                    : "";

            CartItemView v = new CartItemView();
            v.setDbItemId(ci.getId());
            v.setProductId(p.getId());
            v.setProductName(p.getName());
            v.setProductImage(image);
            v.setPrice(price);
            v.setQuantity(ci.getQuantity());
            v.setColor(ci.getColor());
            v.setSize(ci.getSize());
            views.add(v);
        }
        return views;
    }

    /** Chuyen session cart -> CartItemView list */
    private List<CartItemView> sessionToViews(List<SessionCartItem> items) {
        List<CartItemView> views = new ArrayList<>();
        for (SessionCartItem si : items) {
            CartItemView v = new CartItemView();
            v.setProductId(si.getId());
            v.setProductName(si.getProductName());
            v.setProductImage(si.getProductImage());
            v.setPrice(si.getPrice());
            v.setQuantity(si.getQuantity());
            v.setColor(si.getColor());
            v.setSize(si.getSize());
            // dbItemId = null -> dung productId lam fallback id
            views.add(v);
        }
        return views;
    }

    private double calcDiscount(HttpSession session, double subTotal) {
        Coupon coupon = (Coupon) session.getAttribute("appliedCoupon");
        if (coupon == null || coupon.getValue() == null) return 0;
        double disc = (coupon.getType() != null && coupon.getType() == 1)
                ? subTotal * coupon.getValue() / 100.0
                : coupon.getValue();
        if (coupon.getType() != null && coupon.getType() == 1
                && coupon.getMaxDiscount() != null && disc > coupon.getMaxDiscount()) {
            disc = coupon.getMaxDiscount();
        }
        return Math.min(disc, subTotal);
    }
}
