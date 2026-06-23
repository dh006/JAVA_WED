package com.shop.clothing_store.controller.admin;

import com.shop.clothing_store.model.Category;
import com.shop.clothing_store.model.Product;
import com.shop.clothing_store.repository.CategoryRepository;
import com.shop.clothing_store.repository.ProductRepository;
import com.shop.clothing_store.service.ActivityLogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ActivityLogService logService;

    // ==========================
    // 1. Danh sách
    // ==========================
    @GetMapping
    public String index(Model model) {
        List<Category> categories = categoryRepository.findAll();
        // Đếm số sản phẩm trong mỗi category
        model.addAttribute("categories", categories);
        model.addAttribute("activePage", "categories");
        return "admin/categories/list";
    }

    // ==========================
    // 2. Form tạo mới
    // ==========================
    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("activePage", "categories");
        return "admin/categories/create";
    }

    // ==========================
    // 3. Lưu mới
    // ==========================
    @PostMapping("/store")
    public String store(@ModelAttribute Category category, HttpSession session) {
        categoryRepository.save(category);
        logService.log(session, "CREATE_CATEGORY", "Đã thêm danh mục: " + category.getName());
        return "redirect:/admin/categories?success";
    }

    // ==========================
    // 4. Form chỉnh sửa
    // ==========================
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        Category category = categoryRepository.findById(id).orElse(null);
        if (category == null) return "redirect:/admin/categories";
        model.addAttribute("category", category);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("activePage", "categories");
        return "admin/categories/edit";
    }

    // ==========================
    // 5. Cập nhật
    // ==========================
    @PostMapping("/update/{id}")
    public String update(@PathVariable Integer id,
                         @ModelAttribute Category category,
                         HttpSession session) {
        Category old = categoryRepository.findById(id).orElse(null);
        if (old != null) {
            old.setName(category.getName());
            old.setSlug(category.getSlug());
            old.setStatus(category.getStatus());
            old.setDescription(category.getDescription());
            old.setImage(category.getImage());
            if (category.getParent() != null && category.getParent().getId() != null) {
                // Không cho chọn chính nó làm parent
                if (!category.getParent().getId().equals(id)) {
                    categoryRepository.findById(category.getParent().getId())
                        .ifPresent(old::setParent);
                }
            } else {
                old.setParent(null);
            }
            categoryRepository.save(old);
            logService.log(session, "UPDATE_CATEGORY", "Đã cập nhật danh mục: " + old.getName());
        }
        return "redirect:/admin/categories?success";
    }

    // ==========================
    // 6. Xóa danh mục
    //    - Gỡ null category_id ở products trước
    //    - Gỡ parent ở sub-categories trước
    // ==========================
    @Transactional
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, HttpSession session) {
        categoryRepository.findById(id).ifPresent(category -> {

            // 1. Null FK category_id trong tất cả sản phẩm thuộc danh mục này
            List<Product> linkedProducts = productRepository.findByCategoryId(id);
            if (linkedProducts != null && !linkedProducts.isEmpty()) {
                linkedProducts.forEach(p -> p.setCategory(null));
                productRepository.saveAll(linkedProducts);
            }

            // 2. Gỡ parent của các sub-category
            if (category.getChildren() != null && !category.getChildren().isEmpty()) {
                category.getChildren().forEach(child -> child.setParent(null));
                categoryRepository.saveAll(category.getChildren());
            }

            // 3. Xóa category
            categoryRepository.delete(category);
            logService.log(session, "DELETE_CATEGORY",
                "Đã xóa danh mục: " + category.getName() + " (ID: " + id + ")"
                + (linkedProducts != null && !linkedProducts.isEmpty()
                    ? " — " + linkedProducts.size() + " sản phẩm đã được gỡ liên kết" : ""));
        });
        return "redirect:/admin/categories?deleted";
    }
}
