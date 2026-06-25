package com.shop.clothing_store.controller.admin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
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
import com.shop.clothing_store.repository.CartItemRepository;
import com.shop.clothing_store.repository.CategoryRepository;
import com.shop.clothing_store.repository.OrderItemRepository;
import com.shop.clothing_store.repository.ProductRepository;
import com.shop.clothing_store.repository.WishlistRepository;
import com.shop.clothing_store.service.ActivityLogService;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin/products")
public class ProductAdminController {

    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private WishlistRepository wishlistRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private ActivityLogService logService;

    public ProductAdminController(CategoryRepository categoryRepository, BrandRepository brandRepository) {
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
    }

    private final String UPLOAD_DIR = "uploads/";

    // =========================
    // 1. Danh sách sản phẩm (Không lấy sản phẩm đã xóa soft delete)
    // =========================
    @GetMapping
    public String index(Model model) {
        List<Product> activeProducts = productRepository.findAllOptimized().stream()
                .filter(p -> p.getDeleted() == null || !p.getDeleted())
                .collect(Collectors.toList());
        model.addAttribute("products", activeProducts);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("brands", brandRepository.findAll());
        model.addAttribute("activePage", "products");
        return "admin/products/list";
    }

    // =========================
    // 2. Thùng rác (Danh sách sản phẩm đã xóa soft delete)
    // =========================
    @GetMapping("/trash")
    public String trash(Model model) {
        List<Product> deletedProducts = productRepository.findAllOptimized().stream()
                .filter(p -> p.getDeleted() != null && p.getDeleted())
                .collect(Collectors.toList());
        model.addAttribute("products", deletedProducts);
        model.addAttribute("activePage", "products");
        return "admin/products/trash";
    }

    // =========================
    // 3. Form thêm mới
    // =========================
    @GetMapping("/create")
    public String create(Model model) {
        Product product = new Product();
        product.setAttributes(new ArrayList<>()); 
        product.setProductImages(new ArrayList<>());
        
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("brands", brandRepository.findAll());
        model.addAttribute("activePage", "products");
        return "admin/products/create";
    }

    // =========================
    // 4. Lưu sản phẩm mới (Store)
    // =========================
    @PostMapping("/create")
    public String store(@ModelAttribute Product product,
                        @RequestParam(value = "fileImage", required = false) MultipartFile fileImage,
                        @RequestParam(value = "albumFiles", required = false) MultipartFile[] albumFiles,
                        @RequestParam(value = "albumUrls", required = false) List<String> albumUrls,
                        @RequestParam(value = "sizeGuideFile", required = false) MultipartFile sizeGuideFile,
                        HttpSession session) throws IOException {

        // A. Anh dai dien
        if (fileImage != null && !fileImage.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + fileImage.getOriginalFilename();
            saveFile(fileImage, fileName);
            product.setThumbnail("/uploads/" + fileName);
        }

        // A2. Size guide file
        if (sizeGuideFile != null && !sizeGuideFile.isEmpty()) {
            String sgFileName = UUID.randomUUID() + "_sizeguide_" + sizeGuideFile.getOriginalFilename();
            saveFile(sizeGuideFile, sgFileName);
            product.setSizeGuideImage("/uploads/" + sgFileName);
        }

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

        // D. Entity mapping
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

        // E. Attributes
        if (product.getAttributes() != null) {
            product.getAttributes().removeIf(attr ->
                attr.getSize() == null || attr.getSize().isBlank());
            for (ProductAttribute attr : product.getAttributes()) {
                attr.setProduct(product);
            }
        }

        // F. Slug
        if (product.getSlug() == null || product.getSlug().isBlank()) {
            product.setSlug(generateSlug(product.getName()));
        }

        // G. SKU
        if (product.getSku() == null || product.getSku().isBlank()) {
            product.setSku("SKU-" + System.currentTimeMillis());
        }

        product.setDeleted(false); // Đảm bảo active

        productRepository.save(product);
        logService.log(session, "CREATE_PRODUCT", "Đã thêm sản phẩm mới: " + product.getName() + " (ID: " + product.getId() + ")");
        return "redirect:/admin/products?success";
    }

    // =========================
    // 5. Form chỉnh sửa (Edit)
    // =========================
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với ID: " + id));

        model.addAttribute("product", product);
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("brands", brandRepository.findAll());
        model.addAttribute("activePage", "products");
        return "admin/products/edit";
    }

    // =========================
    // 6. Cập nhật sản phẩm (Update)
    // =========================
    @PostMapping("/update/{id}")
    public String update(@PathVariable Integer id, 
                         @ModelAttribute Product product,
                         @RequestParam(value = "fileImage", required = false) MultipartFile fileImage,
                         @RequestParam(value = "thumbnailUrl", required = false) String thumbnailUrl,
                         @RequestParam(value = "albumFiles", required = false) MultipartFile[] productImages,
                         @RequestParam(value = "albumUrls", required = false) List<String> albumUrls,
                         @RequestParam(value = "deleteImageIds", required = false) List<Integer> deleteImageIds,
                         @RequestParam(value = "sizeGuideFile", required = false) MultipartFile sizeGuideFile,
                         HttpSession session) throws IOException {
        
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        // A. Cập nhật thông tin cơ bản
        existingProduct.setName(product.getName());
        existingProduct.setSlug(product.getSlug() == null || product.getSlug().isBlank() ? generateSlug(product.getName()) : product.getSlug());
        existingProduct.setPriceImport(product.getPriceImport());
        existingProduct.setPriceSell(product.getPriceSell());
        existingProduct.setPricePromotion(product.getPricePromotion());
        existingProduct.setStatus(product.getStatus());
        existingProduct.setIsFeatured(product.getIsFeatured());
        existingProduct.setIsNew(product.getIsNew());
        existingProduct.setMaterial(product.getMaterial());
        existingProduct.setGender(product.getGender());
        existingProduct.setTags(product.getTags());
        existingProduct.setMetaTitle(product.getMetaTitle());
        existingProduct.setMetaDescription(product.getMetaDescription());
        existingProduct.setOgImage(product.getOgImage());
        existingProduct.setHoverImage(product.getHoverImage());
        existingProduct.setCategory(
            product.getCategory() != null && product.getCategory().getId() != null
                ? categoryRepository.findById(product.getCategory().getId()).orElse(null) : null
        );
        existingProduct.setBrand(
            product.getBrand() != null && product.getBrand().getId() != null
                ? brandRepository.findById(product.getBrand().getId()).orElse(null) : null
        );
        existingProduct.setSku(product.getSku());
        existingProduct.setDescriptionShort(product.getDescriptionShort());
        existingProduct.setDescriptionFull(product.getDescriptionFull());

        // B. Thumbnail: ưu tiên file upload, sau đó URL nhập tay
        if (fileImage != null && !fileImage.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + fileImage.getOriginalFilename();
            saveFile(fileImage, fileName);
            existingProduct.setThumbnail("/uploads/" + fileName);
        } else if (thumbnailUrl != null && !thumbnailUrl.isBlank()) {
            existingProduct.setThumbnail(thumbnailUrl.trim());
        }

        // B2. Size guide
        if (sizeGuideFile != null && !sizeGuideFile.isEmpty()) {
            String sgFileName = UUID.randomUUID() + "_sizeguide_" + sizeGuideFile.getOriginalFilename();
            saveFile(sizeGuideFile, sgFileName);
            existingProduct.setSizeGuideImage("/uploads/" + sgFileName);
        } else if (product.getSizeGuideImage() != null && !product.getSizeGuideImage().isBlank()) {
            existingProduct.setSizeGuideImage(product.getSizeGuideImage().trim());
        }

        // C. Xóa ảnh album được chọn xóa
        if (deleteImageIds != null && !deleteImageIds.isEmpty()) {
            existingProduct.getProductImages().removeIf(img -> deleteImageIds.contains(img.getId()));
        }

        // D. Thêm ảnh album từ URL
        if (albumUrls != null) {
            for (String url : albumUrls) {
                if (url != null && !url.isBlank()) {
                    ProductImage img = new ProductImage();
                    img.setImageUrl(url.trim());
                    img.setProduct(existingProduct);
                    existingProduct.getProductImages().add(img);
                }
            }
        }

        // E. Thêm ảnh album từ file upload
        if (productImages != null) {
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

        // F. Cập nhật Biến thể (Attributes)
        if (product.getAttributes() != null) {
            existingProduct.getAttributes().clear();
            for (ProductAttribute attr : product.getAttributes()) {
                if (attr.getSize() == null || attr.getSize().isBlank()) continue;
                attr.setProduct(existingProduct);
                existingProduct.getAttributes().add(attr);
            }
        }

        productRepository.save(existingProduct);
        logService.log(session, "UPDATE_PRODUCT", "Đã cập nhật sản phẩm: " + existingProduct.getName() + " (ID: " + existingProduct.getId() + ")");
        return "redirect:/admin/products?success";
    }

    // =========================
    // 7. Xóa tạm thời sản phẩm (Soft Delete)
    // =========================
    @Transactional
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, HttpSession session) {
        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            product.setDeleted(true);
            productRepository.save(product);
            logService.log(session, "SOFT_DELETE_PRODUCT", "Đã chuyển sản phẩm vào thùng rác: " + product.getName() + " (ID: " + id + ")");
        }
        return "redirect:/admin/products?deleted";
    }

    // =========================
    // 8. Khôi phục sản phẩm từ Thùng rác
    // =========================
    @Transactional
    @PostMapping("/restore/{id}")
    public String restore(@PathVariable Integer id, HttpSession session) {
        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            product.setDeleted(false);
            productRepository.save(product);
            logService.log(session, "RESTORE_PRODUCT", "Đã khôi phục sản phẩm: " + product.getName() + " (ID: " + id + ")");
        }
        return "redirect:/admin/products/trash?success";
    }

    // =========================
    // 9. Xóa vĩnh viễn sản phẩm
    // =========================
    @Transactional
    @PostMapping("/delete-permanent/{id}")
    public String deletePermanent(@PathVariable Integer id, HttpSession session) {
        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            String productName = product.getName();
            // 1. Gỡ liên kết FK trong order_items (giữ lại lịch sử đơn hàng)
            orderItemRepository.unlinkByProductId(id);
            // 2. Xóa cart_items tham chiếu sản phẩm này
            cartItemRepository.deleteByProductId(id);
            // 3. Xóa wishlist tham chiếu sản phẩm này
            wishlistRepository.deleteByProductId(id);
            // 4. Xóa sản phẩm (cascade xóa attributes + productImages tự động)
            productRepository.deleteById(id);
            logService.log(session, "HARD_DELETE_PRODUCT", "Đã xóa vĩnh viễn sản phẩm: " + productName + " (ID: " + id + ")");
        }
        return "redirect:/admin/products/trash?deleted";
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