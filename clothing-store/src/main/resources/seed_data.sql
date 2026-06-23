-- ============================================================
-- SEED DATA - ATELIER Clothing Store
-- Chạy file này trực tiếp trên MySQL Workbench hoặc CLI:
--   mysql -u root clothing_diephuynh < seed_data.sql
-- ============================================================

USE clothing_diephuynh;

-- ============================================================
-- 1. CATEGORIES
-- ============================================================
INSERT INTO categories (name, slug, description, status, created_at, updated_at) VALUES
('Áo Thun',       'ao-thun',       'Áo thun nam nữ chất liệu cotton cao cấp',        1, NOW(), NOW()),
('Áo Sơ Mi',      'ao-so-mi',      'Áo sơ mi công sở và casual cho nam nữ',          1, NOW(), NOW()),
('Áo Khoác',      'ao-khoac',      'Áo khoác nỉ, dù, bomber phong cách',             1, NOW(), NOW()),
('Quần Jeans',    'quan-jeans',     'Quần jeans nam nữ đa dạng kiểu dáng',            1, NOW(), NOW()),
('Quần Tây',      'quan-tay',      'Quần tây công sở, quần âu',                      1, NOW(), NOW()),
('Quần Short',    'quan-short',     'Quần short thể thao và casual',                  1, NOW(), NOW()),
('Đầm Váy',       'dam-vay',       'Đầm váy nữ từ basic đến dự tiệc',               1, NOW(), NOW()),
('Phụ Kiện',      'phu-kien',      'Thắt lưng, mũ, túi và các phụ kiện thời trang', 1, NOW(), NOW());

-- ============================================================
-- 2. BRANDS
-- ============================================================
INSERT INTO brands (name, slug, description, status, created_at, updated_at) VALUES
('Atelier',     'atelier',     'Thương hiệu nội địa cao cấp của chúng tôi',          1, NOW(), NOW()),
('Routine',     'routine',     'Streetwear Việt Nam chất lượng cao',                  1, NOW(), NOW()),
('Local Brand', 'local-brand', 'Thương hiệu Việt thời trang đường phố',              1, NOW(), NOW()),
('Canifa',      'canifa',      'Thời trang gia đình Việt Nam uy tín',                 1, NOW(), NOW()),
('Owen',        'owen',        'Thời trang công sở nam cao cấp',                      1, NOW(), NOW());

-- ============================================================
-- 3. PRODUCTS (20 sản phẩm thật với ảnh từ Unsplash)
-- ============================================================

-- Lấy ID để dùng trong FK
SET @cat_ao_thun    = (SELECT id FROM categories WHERE slug = 'ao-thun'    LIMIT 1);
SET @cat_ao_so_mi   = (SELECT id FROM categories WHERE slug = 'ao-so-mi'   LIMIT 1);
SET @cat_ao_khoac   = (SELECT id FROM categories WHERE slug = 'ao-khoac'   LIMIT 1);
SET @cat_quan_jeans = (SELECT id FROM categories WHERE slug = 'quan-jeans'  LIMIT 1);
SET @cat_quan_tay   = (SELECT id FROM categories WHERE slug = 'quan-tay'   LIMIT 1);
SET @cat_quan_short = (SELECT id FROM categories WHERE slug = 'quan-short'  LIMIT 1);
SET @cat_dam_vay    = (SELECT id FROM categories WHERE slug = 'dam-vay'    LIMIT 1);
SET @cat_phu_kien   = (SELECT id FROM categories WHERE slug = 'phu-kien'   LIMIT 1);

SET @brand_atelier  = (SELECT id FROM brands WHERE slug = 'atelier'     LIMIT 1);
SET @brand_routine  = (SELECT id FROM brands WHERE slug = 'routine'     LIMIT 1);
SET @brand_local    = (SELECT id FROM brands WHERE slug = 'local-brand' LIMIT 1);
SET @brand_canifa   = (SELECT id FROM brands WHERE slug = 'canifa'      LIMIT 1);
SET @brand_owen     = (SELECT id FROM brands WHERE slug = 'owen'        LIMIT 1);

-- ---- ÁO THUN ----
INSERT INTO products (name, slug, sku, price_import, price_sell, price_promotion,
    thumbnail, description_short, description_full,
    category_id, brand_id, status, is_new, is_featured, deleted,
    material, gender, tags, created_at, updated_at) VALUES

('Áo Thun Cotton Trắng Oversize',
 'ao-thun-cotton-trang-oversize', 'AT-001',
 120000, 285000, 229000,
 'https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=600',
 'Áo thun oversize 100% cotton organic, form rộng unisex thoải mái.',
 '<p>Chất liệu 100% cotton organic cao cấp, thấm hút mồ hôi tốt. Form oversize unisex phù hợp cả nam lẫn nữ. Đường may chắc chắn, màu trắng dễ phối đồ.</p>',
 @cat_ao_thun, @brand_atelier, 1, 1, 1, 0,
 '100% Cotton Organic', 'Unisex', 'ao thun, oversize, cotton, basic, trang',
 NOW(), NOW()),

('Áo Thun Đen Basic Slim Fit',
 'ao-thun-den-basic-slim-fit', 'AT-002',
 95000, 245000, NULL,
 'https://images.unsplash.com/photo-1618354691373-d851c5c3a990?w=600',
 'Áo thun đen basic slim fit, must-have trong tủ đồ.',
 '<p>Áo thun form slim fit ôm body vừa phải. Chất cotton 65% + polyester 35% giúp áo giữ form tốt. Màu đen cơ bản dễ phối với mọi loại quần.</p>',
 @cat_ao_thun, @brand_routine, 1, 1, 0, 0,
 'Cotton 65% Polyester 35%', 'Nam', 'ao thun, den, basic, slim fit',
 NOW(), NOW()),

('Áo Thun Kẻ Sọc Navy Classic',
 'ao-thun-ke-soc-navy-classic', 'AT-003',
 110000, 265000, 219000,
 'https://images.unsplash.com/photo-1576566588028-4147f3842f27?w=600',
 'Áo thun kẻ sọc ngang navy - trắng phong cách Pháp cổ điển.',
 '<p>Kẻ sọc ngang navy - trắng kinh điển, phong cách Breton của Pháp. Chất cotton mịn màng, thoáng mát. Form regular fit phù hợp mọi vóc dáng.</p>',
 @cat_ao_thun, @brand_local, 1, 1, 0, 0,
 '100% Cotton', 'Unisex', 'ao thun, ke soc, navy, breton, classic',
 NOW(), NOW()),

('Áo Thun Graphic Print Vintage',
 'ao-thun-graphic-print-vintage', 'AT-004',
 130000, 320000, 269000,
 'https://images.unsplash.com/photo-1503341455253-b2e723bb3dbb?w=600',
 'Áo thun in họa tiết vintage, phong cách retro độc đáo.',
 '<p>In kỹ thuật số độ bền cao, không bong tróc sau nhiều lần giặt. Chất cotton dày 200GSM. Họa tiết vintage retro độc quyền thiết kế bởi Atelier Studio.</p>',
 @cat_ao_thun, @brand_atelier, 1, 1, 1, 0,
 'Cotton 200GSM', 'Unisex', 'ao thun, graphic, vintage, retro, in hinh',
 NOW(), NOW()),

-- ---- ÁO SƠ MI ----
('Áo Sơ Mi Trắng Công Sở Oxford',
 'ao-so-mi-trang-cong-so-oxford', 'ASM-001',
 180000, 420000, NULL,
 'https://images.unsplash.com/photo-1603252109303-2751441dd157?w=600',
 'Áo sơ mi trắng vải Oxford cao cấp, phong cách công sở chuyên nghiệp.',
 '<p>Vải Oxford 100% cotton đặc biệt thoáng khí, chống nhăn nhẹ. Cổ áo có lining cứng vừa phải. Phù hợp mặc đi làm hoặc các buổi gặp gỡ trang trọng.</p>',
 @cat_ao_so_mi, @brand_owen, 1, 1, 0, 0,
 'Oxford Cotton 100%', 'Nam', 'ao so mi, trang, cong so, oxford, nam',
 NOW(), NOW()),

('Áo Sơ Mi Flannel Kẻ Ô Caro',
 'ao-so-mi-flannel-ke-o-caro', 'ASM-002',
 160000, 380000, 319000,
 'https://images.unsplash.com/photo-1598033129183-c4f50c736f10?w=600',
 'Áo sơ mi flannel kẻ ô caro phong cách casual Mỹ.',
 '<p>Vải flannel mềm mại ấm áp cho mùa thu đông. Họa tiết caro kinh điển phối nhiều màu. Form regular fit thoải mái khi mặc cả ngày.</p>',
 @cat_ao_so_mi, @brand_local, 1, 1, 0, 0,
 'Flannel 100% Cotton', 'Nam', 'ao so mi, flannel, caro, casual',
 NOW(), NOW()),

('Áo Sơ Mi Nữ Linen Pastel',
 'ao-so-mi-nu-linen-pastel', 'ASM-003',
 150000, 360000, 299000,
 'https://images.unsplash.com/photo-1594938298603-c8148c4b5a0e?w=600',
 'Áo sơ mi nữ chất linen tự nhiên, tông pastel nhẹ nhàng.',
 '<p>Linen tự nhiên 100% mát mẻ, phù hợp mặc hè. Tông màu pastel nhẹ nhàng nữ tính. Tay áo có thể gập lên tạo phong cách casual.</p>',
 @cat_ao_so_mi, @brand_atelier, 1, 1, 1, 0,
 'Linen 100%', 'Nữ', 'ao so mi, nu, linen, pastel, mat',
 NOW(), NOW()),

-- ---- ÁO KHOÁC ----
('Áo Khoác Bomber Đen Premium',
 'ao-khoac-bomber-den-premium', 'AK-001',
 350000, 780000, 649000,
 'https://images.unsplash.com/photo-1551028719-00167b16eac5?w=600',
 'Áo khoác bomber đen premium, lót lông ấm áp phong cách streetwear.',
 '<p>Chất liệu polyester cao cấp ngoài, lót lông nhân tạo ấm áp bên trong. Khóa kéo YKK chắc chắn. Phong cách bomber kinh điển không bao giờ lỗi mốt.</p>',
 @cat_ao_khoac, @brand_routine, 1, 1, 1, 0,
 'Polyester + Lót Lông', 'Unisex', 'ao khoac, bomber, den, streetwear, premium',
 NOW(), NOW()),

('Áo Khoác Dù Nhẹ Windbreaker',
 'ao-khoac-du-nhe-windbreaker', 'AK-002',
 220000, 520000, 429000,
 'https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=600',
 'Áo khoác dù nhẹ chống gió nhẹ, gấp gọn bỏ túi tiện lợi.',
 '<p>Chất dù siêu nhẹ, chống gió và nước nhẹ. Có thể gấp gọn vào túi áo. Màu sắc tươi sáng trẻ trung. Phù hợp đi du lịch, đi xe máy.</p>',
 @cat_ao_khoac, @brand_local, 1, 1, 0, 0,
 'Nylon Dù Cao Cấp', 'Unisex', 'ao khoac, du, nhe, windbreaker, chong gio',
 NOW(), NOW()),

-- ---- QUẦN JEANS ----
('Quần Jeans Nam Skinny Xanh Đậm',
 'quan-jeans-nam-skinny-xanh-dam', 'QJ-001',
 250000, 580000, NULL,
 'https://images.unsplash.com/photo-1542272604-787c3835535d?w=600',
 'Quần jeans skinny fit xanh đậm, co giãn 4 chiều thoải mái.',
 '<p>Denim 98% cotton + 2% elastane co giãn 4 chiều. Màu xanh indigo đậm đẹp. Wash nhẹ tạo vẻ tự nhiên. Skinny fit ôm form làm nổi bật đôi chân.</p>',
 @cat_quan_jeans, @brand_owen, 1, 1, 0, 0,
 'Denim 98% Cotton 2% Elastane', 'Nam', 'quan jeans, skinny, xanh dam, co gian',
 NOW(), NOW()),

('Quần Jeans Nữ Mom Jeans Vintage',
 'quan-jeans-nu-mom-jeans-vintage', 'QJ-002',
 230000, 545000, 449000,
 'https://images.unsplash.com/photo-1541099649105-f69ad21f3246?w=600',
 'Quần jeans nữ mom jeans cạp cao phong cách vintage 90s.',
 '<p>Mom jeans cạp cao tôn dáng, phong cách vintage 90s đang hot trend. Wash rách nhẹ tự nhiên. Chất denim mềm mại thoải mái.</p>',
 @cat_quan_jeans, @brand_routine, 1, 1, 1, 0,
 'Denim Cotton 100%', 'Nữ', 'quan jeans, nu, mom jeans, vintage, cap cao',
 NOW(), NOW()),

('Quần Jeans Baggy Unisex Xanh Nhạt',
 'quan-jeans-baggy-unisex-xanh-nhat', 'QJ-003',
 260000, 620000, 519000,
 'https://images.unsplash.com/photo-1475178626620-a4d074967452?w=600',
 'Quần jeans baggy unisex xanh nhạt wash đậm phong cách Y2K.',
 '<p>Baggy jeans form rộng phong cách Y2K đang thịnh hành. Xanh nhạt wash đậm nổi bật. Túi hộp tiện lợi. Unisex phù hợp cả nam lẫn nữ.</p>',
 @cat_quan_jeans, @brand_atelier, 1, 1, 0, 0,
 'Denim 100% Cotton', 'Unisex', 'quan jeans, baggy, unisex, xanh nhat, y2k',
 NOW(), NOW()),

-- ---- QUẦN TÂY ----
('Quần Tây Nam Công Sở Đen',
 'quan-tay-nam-cong-so-den', 'QT-001',
 300000, 680000, NULL,
 'https://images.unsplash.com/photo-1473966968600-fa801b869a1a?w=600',
 'Quần tây công sở nam màu đen, vải cao cấp chống nhăn.',
 '<p>Vải polyester viscose cao cấp, chống nhăn, giữ nếp tốt. Màu đen công sở thanh lịch. Form slim fit hiện đại. Phù hợp đi làm, dự tiệc.</p>',
 @cat_quan_tay, @brand_owen, 1, 1, 0, 0,
 'Polyester Viscose', 'Nam', 'quan tay, cong so, den, slim fit, nam',
 NOW(), NOW()),

-- ---- QUẦN SHORT ----
('Quần Short Thun Thể Thao Xám',
 'quan-short-thun-the-thao-xam', 'QS-001',
 90000, 220000, 179000,
 'https://images.unsplash.com/photo-1591195853828-11db59a44f43?w=600',
 'Quần short thun thể thao màu xám, thấm hút mồ hôi tốt.',
 '<p>Chất thun poly-cotton 60/40 thấm hút tốt, khô nhanh. Cạp chun tiện lợi. Thích hợp tập gym, chạy bộ hoặc mặc casual ở nhà.</p>',
 @cat_quan_short, @brand_canifa, 1, 1, 0, 0,
 'Polyester 60% Cotton 40%', 'Nam', 'quan short, the thao, xam, gym',
 NOW(), NOW()),

('Quần Short Jeans Nữ Cạp Cao Rách',
 'quan-short-jeans-nu-cap-cao-rach', 'QS-002',
 120000, 295000, 249000,
 'https://images.unsplash.com/photo-1604176354204-9268737828e4?w=600',
 'Quần short jeans nữ cạp cao rách gấu phong cách hè.',
 '<p>Denim ngắn cạp cao tôn dáng, rách gấu tự nhiên cá tính. Hè không thể thiếu. Màu xanh nhạt tươi sáng.</p>',
 @cat_quan_short, @brand_routine, 1, 1, 1, 0,
 'Denim Cotton 100%', 'Nữ', 'quan short, jeans, nu, cap cao, rach',
 NOW(), NOW()),

-- ---- ĐẦM VÁY ----
('Đầm Midi Hoa Nhí Vintage',
 'dam-midi-hoa-nhi-vintage', 'DV-001',
 280000, 650000, 549000,
 'https://images.unsplash.com/photo-1572804013309-59a88b7e92f1?w=600',
 'Đầm midi hoa nhí vải voan nhẹ, phong cách vintage thanh lịch.',
 '<p>Vải voan cao cấp mềm nhẹ. Họa tiết hoa nhí vintage dịu dàng. Dáng midi vừa phải tôn vóc dáng. Thích hợp mặc đi chơi, đi làm nhẹ nhàng.</p>',
 @cat_dam_vay, @brand_atelier, 1, 1, 1, 0,
 'Vải Voan Cao Cấp', 'Nữ', 'dam, midi, hoa nhi, vintage, voan',
 NOW(), NOW()),

('Váy Chữ A Trơn Tối Giản',
 'vay-chu-a-tron-toi-gian', 'DV-002',
 200000, 480000, NULL,
 'https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=600',
 'Váy chữ A trơn dáng xòe nhẹ, tối giản sang trọng.',
 '<p>Thiết kế chữ A tối giản, dáng xòe nhẹ nữ tính. Màu trơn đa dạng dễ mix. Vải dày dặn không lộ. Phù hợp mọi dịp từ đi làm đến đi chơi.</p>',
 @cat_dam_vay, @brand_canifa, 1, 1, 0, 0,
 'Vải Chiffon Dày', 'Nữ', 'vay, chu a, tron, toi gian, sang trong',
 NOW(), NOW()),

-- ---- PHỤ KIỆN ----
('Mũ Bucket Hat Vải Kaki Beige',
 'mu-bucket-hat-vai-kaki-beige', 'PK-001',
 70000, 185000, 149000,
 'https://images.unsplash.com/photo-1556306535-0f09a537f0a3?w=600',
 'Mũ bucket hat vải kaki beige, phong cách streetwear basic.',
 '<p>Vải kaki bền đẹp, mũ bucket rộng vành che nắng tốt. Màu beige neutral dễ phối. Unisex phù hợp cả nam lẫn nữ.</p>',
 @cat_phu_kien, @brand_local, 1, 1, 0, 0,
 'Vải Kaki 100% Cotton', 'Unisex', 'mu, bucket hat, kaki, beige, streetwear',
 NOW(), NOW()),

('Thắt Lưng Da Thật Nâu Classic',
 'that-lung-da-that-nau-classic', 'PK-002',
 150000, 380000, NULL,
 'https://images.unsplash.com/photo-1624222247344-550fb60583dc?w=600',
 'Thắt lưng da bò thật màu nâu, khóa kim loại mạ vàng bền đẹp.',
 '<p>Da bò thật 100% cao cấp, độ bền cao theo năm tháng. Khóa kim loại mạ vàng chắc chắn. Rộng 3.5cm phù hợp quần jeans và quần tây.</p>',
 @cat_phu_kien, @brand_owen, 1, 0, 0, 0,
 'Da Bò Thật 100%', 'Nam', 'that lung, da that, nau, classic, phu kien',
 NOW(), NOW()),

('Túi Tote Canvas Minimalist',
 'tui-tote-canvas-minimalist', 'PK-003',
 100000, 250000, 199000,
 'https://images.unsplash.com/photo-1548036328-c9fa89d128fa?w=600',
 'Túi tote canvas trắng tối giản, in logo nhỏ gọn.',
 '<p>Canvas cotton dày 12oz bền chắc. Quai vải dày thoải mái. Dung tích lớn đựng được laptop 13inch. Tối giản đẹp mọi outfit.</p>',
 @cat_phu_kien, @brand_atelier, 1, 1, 0, 0,
 'Canvas Cotton 12oz', 'Unisex', 'tui, tote, canvas, minimalist, logo',
 NOW(), NOW());

-- ============================================================
-- 4. PRODUCT ATTRIBUTES (Biến thể màu + size cho mỗi sản phẩm)
-- ============================================================

-- Lấy ID sản phẩm vừa insert
SET @p1  = (SELECT id FROM products WHERE sku = 'AT-001'  LIMIT 1);
SET @p2  = (SELECT id FROM products WHERE sku = 'AT-002'  LIMIT 1);
SET @p3  = (SELECT id FROM products WHERE sku = 'AT-003'  LIMIT 1);
SET @p4  = (SELECT id FROM products WHERE sku = 'AT-004'  LIMIT 1);
SET @p5  = (SELECT id FROM products WHERE sku = 'ASM-001' LIMIT 1);
SET @p6  = (SELECT id FROM products WHERE sku = 'ASM-002' LIMIT 1);
SET @p7  = (SELECT id FROM products WHERE sku = 'ASM-003' LIMIT 1);
SET @p8  = (SELECT id FROM products WHERE sku = 'AK-001'  LIMIT 1);
SET @p9  = (SELECT id FROM products WHERE sku = 'AK-002'  LIMIT 1);
SET @p10 = (SELECT id FROM products WHERE sku = 'QJ-001'  LIMIT 1);
SET @p11 = (SELECT id FROM products WHERE sku = 'QJ-002'  LIMIT 1);
SET @p12 = (SELECT id FROM products WHERE sku = 'QJ-003'  LIMIT 1);
SET @p13 = (SELECT id FROM products WHERE sku = 'QT-001'  LIMIT 1);
SET @p14 = (SELECT id FROM products WHERE sku = 'QS-001'  LIMIT 1);
SET @p15 = (SELECT id FROM products WHERE sku = 'QS-002'  LIMIT 1);
SET @p16 = (SELECT id FROM products WHERE sku = 'DV-001'  LIMIT 1);
SET @p17 = (SELECT id FROM products WHERE sku = 'DV-002'  LIMIT 1);
SET @p18 = (SELECT id FROM products WHERE sku = 'PK-001'  LIMIT 1);
SET @p19 = (SELECT id FROM products WHERE sku = 'PK-002'  LIMIT 1);
SET @p20 = (SELECT id FROM products WHERE sku = 'PK-003'  LIMIT 1);

INSERT INTO product_attributes (product_id, color, size, stock_quantity, price_override) VALUES
-- AT-001 Áo Thun Cotton Trắng Oversize
(@p1, 'Trắng', 'S',  25, NULL), (@p1, 'Trắng', 'M',  40, NULL),
(@p1, 'Trắng', 'L',  35, NULL), (@p1, 'Trắng', 'XL', 20, NULL),
(@p1, 'Kem',   'S',  15, NULL), (@p1, 'Kem',   'M',  30, NULL),

-- AT-002 Áo Thun Đen Basic Slim Fit
(@p2, 'Đen', 'S', 30, NULL), (@p2, 'Đen', 'M', 45, NULL),
(@p2, 'Đen', 'L', 40, NULL), (@p2, 'Đen', 'XL', 25, NULL),

-- AT-003 Áo Thun Kẻ Sọc Navy
(@p3, 'Navy/Trắng', 'S', 20, NULL), (@p3, 'Navy/Trắng', 'M', 35, NULL),
(@p3, 'Navy/Trắng', 'L', 30, NULL),

-- AT-004 Áo Thun Graphic Vintage
(@p4, 'Trắng', 'S', 15, NULL), (@p4, 'Trắng', 'M', 25, NULL),
(@p4, 'Trắng', 'L', 20, NULL), (@p4, 'Đen',   'M', 20, NULL),

-- ASM-001 Áo Sơ Mi Trắng Oxford
(@p5, 'Trắng', 'S', 15, NULL), (@p5, 'Trắng', 'M', 30, NULL),
(@p5, 'Trắng', 'L', 25, NULL), (@p5, 'Trắng', 'XL', 15, NULL),

-- ASM-002 Áo Sơ Mi Flannel Caro
(@p6, 'Đỏ/Đen', 'S', 12, NULL), (@p6, 'Đỏ/Đen', 'M', 20, NULL),
(@p6, 'Đỏ/Đen', 'L', 18, NULL),

-- ASM-003 Áo Sơ Mi Nữ Linen
(@p7, 'Xanh Nhạt', 'S', 20, NULL), (@p7, 'Xanh Nhạt', 'M', 25, NULL),
(@p7, 'Hồng Pastel', 'S', 15, NULL), (@p7, 'Hồng Pastel', 'M', 20, NULL),

-- AK-001 Áo Khoác Bomber Đen
(@p8, 'Đen', 'S', 10, NULL), (@p8, 'Đen', 'M', 18, NULL),
(@p8, 'Đen', 'L', 15, NULL), (@p8, 'Đen', 'XL', 8, NULL),

-- AK-002 Áo Khoác Dù Windbreaker
(@p9, 'Đen', 'S', 15, NULL), (@p9, 'Đen', 'M', 25, NULL),
(@p9, 'Xanh Navy', 'S', 12, NULL), (@p9, 'Xanh Navy', 'M', 20, NULL),

-- QJ-001 Quần Jeans Nam Skinny
(@p10, 'Xanh Đậm', '28', 10, NULL), (@p10, 'Xanh Đậm', '30', 20, NULL),
(@p10, 'Xanh Đậm', '32', 18, NULL), (@p10, 'Xanh Đậm', '34', 12, NULL),

-- QJ-002 Quần Jeans Nữ Mom
(@p11, 'Xanh Nhạt', '25', 12, NULL), (@p11, 'Xanh Nhạt', '26', 18, NULL),
(@p11, 'Xanh Nhạt', '27', 15, NULL), (@p11, 'Xanh Nhạt', '28', 10, NULL),

-- QJ-003 Quần Jeans Baggy
(@p12, 'Xanh Nhạt', '28', 8, NULL), (@p12, 'Xanh Nhạt', '30', 15, NULL),
(@p12, 'Xanh Nhạt', '32', 12, NULL),

-- QT-001 Quần Tây Đen
(@p13, 'Đen', '28', 10, NULL), (@p13, 'Đen', '30', 20, NULL),
(@p13, 'Đen', '32', 18, NULL), (@p13, 'Đen', '34', 10, NULL),

-- QS-001 Quần Short Thun
(@p14, 'Xám', 'S', 20, NULL), (@p14, 'Xám', 'M', 30, NULL),
(@p14, 'Xám', 'L', 25, NULL), (@p14, 'Đen', 'M', 20, NULL),

-- QS-002 Quần Short Jeans Nữ
(@p15, 'Xanh Nhạt', '25', 12, NULL), (@p15, 'Xanh Nhạt', '26', 15, NULL),
(@p15, 'Xanh Nhạt', '27', 10, NULL),

-- DV-001 Đầm Midi Hoa Nhí
(@p16, 'Trắng Hoa', 'S', 10, NULL), (@p16, 'Trắng Hoa', 'M', 15, NULL),
(@p16, 'Trắng Hoa', 'L', 10, NULL),

-- DV-002 Váy Chữ A Trơn
(@p17, 'Đen', 'S', 12, NULL), (@p17, 'Đen', 'M', 18, NULL),
(@p17, 'Trắng', 'S', 10, NULL), (@p17, 'Trắng', 'M', 15, NULL),

-- PK-001 Mũ Bucket Hat
(@p18, 'Beige', 'Free Size', 40, NULL), (@p18, 'Đen', 'Free Size', 35, NULL),

-- PK-002 Thắt Lưng Da
(@p19, 'Nâu', '90cm', 10, NULL), (@p19, 'Nâu', '100cm', 15, NULL),
(@p19, 'Nâu', '110cm', 12, NULL), (@p19, 'Đen', '100cm', 10, NULL),

-- PK-003 Túi Tote Canvas
(@p20, 'Trắng', 'Free Size', 50, NULL), (@p20, 'Đen', 'Free Size', 30, NULL);

-- ============================================================
-- 5. BANNERS MẪU (dùng ảnh Unsplash)
-- ============================================================
INSERT INTO banners (title, image_url, link_url, position, status, sort_order) VALUES
('BST Hè 2024 - Sale đến 30%',
 'https://images.unsplash.com/photo-1469334031218-e382a71b716b?w=1920&h=600&fit=crop',
 '/shop', 'home_hero', 1, 1),
('New Arrivals - Áo Thun Mới',
 'https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=1920&h=600&fit=crop',
 '/shop', 'home_hero', 1, 2),
('Flash Sale Cuối Tuần',
 'https://images.unsplash.com/photo-1445205170230-053b83016050?w=1920&h=600&fit=crop',
 '/sale', 'home_hero', 1, 3),
('Quần Jeans Thu Đông 2024',
 'https://images.unsplash.com/photo-1556905055-8f358a7a47b2?w=1200&h=400&fit=crop',
 '/shop', 'home_mid', 1, 1);

-- ============================================================
-- 6. SHIPPING SETTINGS
-- ============================================================
INSERT INTO shipping_settings (region_name, province, shipping_fee, free_from_amount, estimated_days, note, status) VALUES
('Nội thành TP.HCM',   'Hồ Chí Minh', 20000,  300000, 1, 'Giao trong ngày với đơn đặt trước 14h',   1),
('Ngoại thành TP.HCM', 'Hồ Chí Minh', 35000,  500000, 2, 'Giao trong 1-2 ngày làm việc',            1),
('Hà Nội nội thành',   'Hà Nội',      25000,  350000, 2, 'Giao 1-2 ngày làm việc',                  1),
('Miền Trung',         NULL,           45000,  700000, 3, 'Đà Nẵng, Huế, Nha Trang và các tỉnh lân cận', 1),
('Miền Bắc (tỉnh)',    NULL,           40000,  600000, 3, 'Các tỉnh phía Bắc ngoài Hà Nội',         1),
('Miền Nam (tỉnh)',    NULL,           35000,  500000, 2, 'Các tỉnh ĐBSCL và Đông Nam Bộ',           1),
('Toàn quốc',          NULL,           50000,  800000, 5, 'Áp dụng cho các tỉnh thành còn lại',     1);

-- ============================================================
-- Done! Kiểm tra kết quả:
-- SELECT COUNT(*) FROM categories;  -- 8
-- SELECT COUNT(*) FROM brands;      -- 5
-- SELECT COUNT(*) FROM products;    -- 20
-- SELECT COUNT(*) FROM product_attributes; -- ~70+
-- SELECT COUNT(*) FROM banners;     -- 4
-- SELECT COUNT(*) FROM shipping_settings; -- 7
-- ============================================================
