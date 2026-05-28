package com.shop.clothing_store.controller.admin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.shop.clothing_store.model.Product;
import com.shop.clothing_store.model.ProductAttribute;
import com.shop.clothing_store.model.ProductImage;
import com.shop.clothing_store.repository.BrandRepository;
import com.shop.clothing_store.repository.CategoryRepository;
import com.shop.clothing_store.repository.ProductRepository;
import com.shop.clothing_store.repository.WishlistRepository;

@Controller
@RequestMapping("/admin/products")
public class ProductAdminController {

    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WishlistRepository wishlistRepository;

    public ProductAdminController(CategoryRepository categoryRepository, BrandRepository brandRepository) {
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
    }

    private final String UPLOAD_DIR = "uploads/";

    // =========================
    // 1. Danh sách sản phẩm (Sử dụng hàm Join Fetch đã tối ưu)
    // =========================
    @GetMapping
    public String index(Model model) {
        // Đã đổi sang findAllOptimized() để tránh lỗi N+1 Query trong log
        model.addAttribute("products", productRepository.findAllOptimized()); 
        model.addAttribute("activePage", "products");
        return "admin/products/list";
    }

    // =========================
    // 2. Form thêm mới
    // =========================
    @GetMapping("/create")
    public String create(Model model) {
        Product product = new Product();
        product.setAttributes(new ArrayList<>()); 
        product.setProductImages(new ArrayList<>());
        
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("brands", brandRepository.findAll());
        return "admin/products/create";
    }

    // =========================
    // 3. Lưu sản phẩm mới (Store)
    // =========================
 @PostMapping("/create")
public String store(@ModelAttribute Product product,
                    @RequestParam(value = "fileImage", required = false) MultipartFile fileImage,
                    @RequestParam(value = "albumFiles", required = false) MultipartFile[] albumFiles,
                    @RequestParam(value = "albumUrls", required = false) List<String> albumUrls) throws IOException {

    // A. Anh dai dien: uu tien file upload, neu khong co thi dung URL da nhap vao name="thumbnail"
    if (fileImage != null && !fileImage.isEmpty()) {
        String fileName = UUID.randomUUID() + "_" + fileImage.getOriginalFilename();
        saveFile(fileImage, fileName);
        product.setThumbnail("/uploads/" + fileName);
    }
    // neu thumbnail la URL ngoai (bat dau bang http) thi giu nguyen, khong can lam gi them

    // B. Album anh tu URL
    List<ProductImage> album = new ArrayList<>();
    if (albumUrls != null) {
        for (String url : albumUrls) {
            if (url != null && !url.isBlank()) {
                ProductImage img = new ProductImage();
                img.setImageUrl(url);
                img.setProduct(product);
                album.add(img);
            }
        }
    }

    // C. Album anh tu file upload
    if (albumFiles != null) {
        for (MultipartFile file : albumFiles) {
            if (!file.isEmpty()) {
                String albumFileName = UUID.randomUUID() + "_album_" + file.getOriginalFilename();
                saveFile(file, albumFileName);
                ProductImage img = new ProductImage();
                img.setImageUrl("/uploads/" + albumFileName);
                img.setProduct(product);
                album.add(img);
            }
        }
    }
    if (!album.isEmpty()) {
        product.setProductImages(album);
    }

    // D. Resolve managed Brand and Category entities to avoid TransientPropertyValueException
    if (product.getBrand() != null && product.getBrand().getId() != null) {
        brandRepository.findById(product.getBrand().getId()).ifPresent(product::setBrand);
    } else {
        product.setBrand(null);
    }
    if (product.getCategory() != null && product.getCategory().getId() != null) {
        categoryRepository.findById(product.getCategory().getId()).ifPresent(product::setCategory);
    } else {
        product.setCategory(null);
    }

    // E. Bien the (Attributes) - moi row = 1 mau + 1 size rieng
    if (product.getAttributes() != null) {
        product.getAttributes().removeIf(attr ->
            attr.getColor() == null || attr.getColor().isBlank());
        for (ProductAttribute attr : product.getAttributes()) {
            attr.setProduct(product);
        }
    }

    // F. Slug tu dong
    if (product.getSlug() == null || product.getSlug().isBlank()) {
        product.setSlug(generateSlug(product.getName()));
    }

    // G. SKU tu dong
    if (product.getSku() == null || product.getSku().isBlank()) {
        product.setSku("SKU-" + System.currentTimeMillis());
    }

    productRepository.save(product);
    return "redirect:/admin/products?success";
}

    // =========================
    // 4. Form chỉnh sửa (Edit)
    // =========================
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

        model.addAttribute("product", product);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("brands", brandRepository.findAll());
        return "admin/products/edit";
    }

    // =========================
    // 5. Cập nhật sản phẩm (Update)
    // =========================
    @PostMapping("/update/{id}")
    public String update(@PathVariable Integer id, 
                         @ModelAttribute Product product,
                         @RequestParam(value = "fileImage", required = false) MultipartFile fileImage,
                         @RequestParam(value = "productImages", required = false) MultipartFile[] productImages) throws IOException {
        
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        // A. Cập nhật thông tin cơ bản
        existingProduct.setName(product.getName());
        existingProduct.setSlug(product.getSlug() == null || product.getSlug().isBlank() ? generateSlug(product.getName()) : product.getSlug());
        existingProduct.setPriceSell(product.getPriceSell());
        existingProduct.setPricePromotion(product.getPricePromotion());
        existingProduct.setStatus(product.getStatus());
        existingProduct.setIsFeatured(product.getIsFeatured());
        existingProduct.setIsNew(product.getIsNew());
        existingProduct.setCategory(
            product.getCategory() != null && product.getCategory().getId() != null
                ? categoryRepository.findById(product.getCategory().getId()).orElse(null)
                : null
        );
        existingProduct.setBrand(
            product.getBrand() != null && product.getBrand().getId() != null
                ? brandRepository.findById(product.getBrand().getId()).orElse(null)
                : null
        );
        existingProduct.setSku(product.getSku());
        existingProduct.setDescriptionShort(product.getDescriptionShort());
        existingProduct.setDescriptionFull(product.getDescriptionFull());

        // B. Cập nhật Thumbnail (nếu có file mới)
        if (fileImage != null && !fileImage.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + fileImage.getOriginalFilename();
            saveFile(fileImage, fileName);
            existingProduct.setThumbnail("/uploads/" + fileName);
        }

        // C. Cập nhật Album ảnh mới (Thêm vào album hiện tại)
        if (productImages != null && productImages.length > 0) {
            for (MultipartFile file : productImages) {
                if (!file.isEmpty()) {
                    String albumFileName = UUID.randomUUID() + "_album_" + file.getOriginalFilename();
                    saveFile(file, albumFileName);
                    
                    ProductImage img = new ProductImage();
                    img.setImageUrl("/uploads/" + albumFileName);
                    img.setProduct(existingProduct);
                    existingProduct.getProductImages().add(img);
                }
            }
        }

        // D. Cập nhật Biến thể (Attributes) - moi row = 1 mau + 1 size rieng
        if (product.getAttributes() != null) {
            existingProduct.getAttributes().clear();
            for (ProductAttribute attr : product.getAttributes()) {
                if (attr.getColor() == null || attr.getColor().isBlank()) continue;
                attr.setProduct(existingProduct);
                existingProduct.getAttributes().add(attr);
            }
        }

        productRepository.save(existingProduct);
        return "redirect:/admin/products";
    }

    // =========================
    // 6. Xóa sản phẩm
    // =========================
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        // Xóa wishlist entries liên quan trước để tránh foreign key constraint
        wishlistRepository.deleteByProductId(id);
        productRepository.deleteById(id);
        return "redirect:/admin/products";
    }

    // Hàm tiện ích: Lưu file
    private void saveFile(MultipartFile file, String fileName) throws IOException {
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        try (var inputStream = file.getInputStream()) {
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    // Hàm tiện ích: Tạo slug
    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("(^-|-$)", "");
    }
}