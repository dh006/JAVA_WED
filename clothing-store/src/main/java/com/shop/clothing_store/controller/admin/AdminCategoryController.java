package com.shop.clothing_store.controller.admin;

import com.shop.clothing_store.model.Category;
import com.shop.clothing_store.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    @Autowired
    private CategoryRepository categoryRepository;

    // danh sách
    @GetMapping
    public String index(Model model) {
        List<Category> categories = categoryRepository.findAll();
        model.addAttribute("categories", categories);
        model.addAttribute("activePage", "categories");
        return "admin/categories/list";
    }

    // form create
  @GetMapping("/create")
public String create(Model model) {

    List<Category> categories = categoryRepository.findAll(); // 👈 thêm dòng này

    model.addAttribute("categories", categories); // 👈 thêm dòng này
    model.addAttribute("category", new Category());

    return "admin/categories/create";
}
    // lưu
    @PostMapping("/store")
    public String store(@ModelAttribute Category category) {
        categoryRepository.save(category);
        return "redirect:/admin/categories";
    }

    // form edit
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        Category category = categoryRepository.findById(id).orElse(null);
        model.addAttribute("category", category);
        model.addAttribute("categories", categoryRepository.findAll());
        return "admin/categories/edit";
    }

    // update
    @PostMapping("/update/{id}")
    public String update(@PathVariable Integer id, @ModelAttribute Category category) {

        Category old = categoryRepository.findById(id).orElse(null);

        if (old != null) {
            old.setName(category.getName());
            old.setSlug(category.getSlug());
            old.setStatus(category.getStatus());
            old.setDescription(category.getDescription());
            // update parent
            if (category.getParent() != null && category.getParent().getId() != null) {
                categoryRepository.findById(category.getParent().getId())
                    .ifPresent(old::setParent);
            } else {
                old.setParent(null);
            }
            categoryRepository.save(old);
        }

        return "redirect:/admin/categories";
    }

    // delete
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        categoryRepository.findById(id).ifPresent(category -> {
            // Detach all children from this parent before deleting
            if (category.getChildren() != null) {
                for (Category child : category.getChildren()) {
                    child.setParent(null);
                    categoryRepository.save(child);
                }
            }
            categoryRepository.delete(category);
        });
        return "redirect:/admin/categories";
    }
}