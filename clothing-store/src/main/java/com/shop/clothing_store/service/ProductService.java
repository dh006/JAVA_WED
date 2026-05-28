package com.shop.clothing_store.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.shop.clothing_store.model.Product;
import com.shop.clothing_store.repository.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    // =========================
    // Lấy tất cả sản phẩm
    // =========================
    public List<Product> getAll() {
        return productRepository.findAll();
    }

    public Product save(Product product) {

    if (product.getSlug() == null || product.getSlug().isEmpty()) {
        product.setSlug(product.getName()
                .toLowerCase()
                .replaceAll("[^a-z0-9]", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", ""));
    }

    if (product.getSku() == null || product.getSku().isEmpty()) {
        product.setSku("SKU-" + System.currentTimeMillis());
    }

    return productRepository.save(product);
}
    // =========================
    // Lấy theo ID (an toàn)
    // =========================
    public Product getById(Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id = " + id));
    }

    // =========================
    // Tạo / lưu sản phẩm
  
    // =========================
    // Update sản phẩm
    // =========================
    public Product update(Integer id, Product newProduct) {

        Product old = getById(id);

        old.setName(newProduct.getName());
        old.setSlug(newProduct.getSlug());
        old.setPriceSell(newProduct.getPriceSell());
        old.setPricePromotion(newProduct.getPricePromotion());
        old.setStatus(newProduct.getStatus());

        return productRepository.save(old);
    }

    // =========================
    // Xóa sản phẩm
    // =========================
    public void delete(Integer id) {

        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found");
        }

        productRepository.deleteById(id);
    }
}