package com.shop.clothing_store.service;

import com.shop.clothing_store.model.Order;
import com.shop.clothing_store.model.OrderItem;
import com.shop.clothing_store.model.Product;
import com.shop.clothing_store.repository.OrderRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // ================= FIND BY ID =================
    public Optional<Order> getOrderById(Integer id) {
        return orderRepository.findById(id);
    }

    // ================= SAVE ORDER =================
    public Order saveOrder(Order order) {
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                item.setOrder(order);
                Product product = item.getProduct();
                if (product != null) {
                    if (item.getProductName() == null) {
                        item.setProductName(product.getName());
                    }
                    if (item.getPrice() == null) {
                        Double price = product.getPricePromotion() != null
                                ? product.getPricePromotion()
                                : product.getPriceSell();

                        item.setPrice(price != null ? BigDecimal.valueOf(price) : BigDecimal.ZERO);
                    }
                }
            }
        }
        calculateTotals(order);
        return orderRepository.save(order);
    }

    // ================= CALCULATE TOTAL =================
    private void calculateTotals(Order order) {
        BigDecimal totalItemsPrice = BigDecimal.ZERO;
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                if (item.getTotalPrice() != null) {
                    totalItemsPrice = totalItemsPrice.add(item.getTotalPrice());
                }
            }
        }
        order.setTotalItemsPrice(totalItemsPrice);
        BigDecimal discount = order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO;
        BigDecimal shipping = order.getShippingFee() != null ? order.getShippingFee() : BigDecimal.ZERO;
        order.setGrandTotal(totalItemsPrice.subtract(discount).add(shipping));
    }

    public BigDecimal getTotalRevenue() {
        return orderRepository.sumGrandTotal();
    }

    public List<Order> getLatestOrders(int n) {
        return orderRepository.findTopNByOrderByCreatedAtDesc(PageRequest.of(0, n));
    }

    public Long countByStatus(Integer status) {
        return orderRepository.countByStatus(status);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}