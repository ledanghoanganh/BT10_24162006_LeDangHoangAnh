-- ============================================================================
-- DỮ LIỆU MẪU VIDEOHUB (MySQL 8+)
-- Mật khẩu chung của toàn bộ tài khoản mẫu: 123456
-- ============================================================================

USE BanHang;

-- 1. Roles
INSERT IGNORE INTO roles (name) VALUES ('ROLE_ADMIN');
INSERT IGNORE INTO roles (name) VALUES ('ROLE_MANAGER');
INSERT IGNORE INTO roles (name) VALUES ('ROLE_USER');

-- 2. Users mẫu (password = BCrypt("123456"))
INSERT INTO users (email, username, fullname, password, avatar, roleid, phone, createddate, status, role_id)
SELECT 'admin@videohub.vn', 'admin', 'System Administrator',
       '$2a$10$4snpLSnZvTiSolxz/ohrieRDqwX5ovMyCYINeoi.XLCqEGXD7FmgK',
       '/images/avatar.jpg', 1, '0901000001', NOW(), 1, r.id
FROM roles r WHERE r.name = 'ROLE_ADMIN'
  AND NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (email, username, fullname, password, avatar, roleid, phone, createddate, status, role_id)
SELECT 'manager01@videohub.vn', 'manager01', 'Trần Quản Lý',
       '$2a$10$4snpLSnZvTiSolxz/ohrieRDqwX5ovMyCYINeoi.XLCqEGXD7FmgK',
       '/images/avatar.jpg', 2, '0901000002', NOW(), 1, r.id
FROM roles r WHERE r.name = 'ROLE_MANAGER'
  AND NOT EXISTS (SELECT 1 FROM users WHERE username = 'manager01');

INSERT INTO users (email, username, fullname, password, avatar, roleid, phone, createddate, status, role_id)
SELECT 'user01@gmail.com', 'user01', 'Lê Đặng Hoàng Anh',
       '$2a$10$4snpLSnZvTiSolxz/ohrieRDqwX5ovMyCYINeoi.XLCqEGXD7FmgK',
       '/images/avatar.jpg', 5, '0901000003', NOW(), 1, r.id
FROM roles r WHERE r.name = 'ROLE_USER'
  AND NOT EXISTS (SELECT 1 FROM users WHERE username = 'user01');

-- 3. Categories mẫu
INSERT INTO categories (CategoryName, Images, Status)
SELECT 'Lập trình Java & Spring', 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=500', 1
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE CategoryName = 'Lập trình Java & Spring');

INSERT INTO categories (CategoryName, Images, Status)
SELECT 'Cơ sở dữ liệu', 'https://images.unsplash.com/photo-1544383835-bda2bc66a55d?w=500', 1
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE CategoryName = 'Cơ sở dữ liệu');

INSERT INTO categories (CategoryName, Images, Status)
SELECT 'Giao diện Web', 'https://images.unsplash.com/photo-1507238691740-187a5b1d37b8?w=500', 1
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE CategoryName = 'Giao diện Web');

INSERT INTO categories (CategoryName, Images, Status)
SELECT 'Công cụ & DevOps', 'https://images.unsplash.com/photo-1556075798-4825dfaaf498?w=500', 1
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE CategoryName = 'Công cụ & DevOps');

-- 4. Videos YouTube mẫu
INSERT IGNORE INTO videos (VideoId, Title, Description, Poster, VideoPath, Views, Active, CreatedDate, userId, CategoryId)
SELECT 'YT_SPRING_BOOT',
       'Spring Boot Full Course — Xây dựng ứng dụng Web hiện đại',
       'Hướng dẫn toàn diện Spring Boot, JPA, REST API và kiến trúc MVC.',
       'https://img.youtube.com/vi/9SGDpanrc8U/hqdefault.jpg',
       'https://www.youtube.com/watch?v=9SGDpanrc8U',
       128, 1, NOW(), u.id, c.CategoryId
FROM users u, categories c
WHERE u.username = 'user01' AND c.CategoryName = 'Lập trình Java & Spring';

INSERT IGNORE INTO videos (VideoId, Title, Description, Poster, VideoPath, Views, Active, CreatedDate, userId, CategoryId)
SELECT 'YT_SPRING_SEC',
       'Spring Security — Xác thực & Phân quyền chuyên sâu',
       'Tìm hiểu SecurityFilterChain, UserDetailsService, BCrypt và phân quyền theo Role.',
       'https://img.youtube.com/vi/b9O9NI-fw3o/hqdefault.jpg',
       'https://www.youtube.com/watch?v=b9O9NI-fw3o',
       95, 1, NOW(), u.id, c.CategoryId
FROM users u, categories c
WHERE u.username = 'user01' AND c.CategoryName = 'Lập trình Java & Spring';

INSERT IGNORE INTO videos (VideoId, Title, Description, Poster, VideoPath, Views, Active, CreatedDate, userId, CategoryId)
SELECT 'YT_JAVA_21',
       'Java & Lập trình hướng đối tượng thực chiến',
       'Nền tảng Java Core, OOP, Collections và Stream API cho dự án Spring Boot.',
       'https://img.youtube.com/vi/eIrMbAQSU34/hqdefault.jpg',
       'https://www.youtube.com/watch?v=eIrMbAQSU34',
       214, 1, NOW(), u.id, c.CategoryId
FROM users u, categories c
WHERE u.username = 'user01' AND c.CategoryName = 'Lập trình Java & Spring';

INSERT IGNORE INTO videos (VideoId, Title, Description, Poster, VideoPath, Views, Active, CreatedDate, userId, CategoryId)
SELECT 'YT_MYSQL_JPA',
       'Thiết kế CSDL MySQL & Spring Data JPA',
       'Thực hành thiết kế quan hệ 1-N, truy vấn JPQL và tối ưu Hibernate.',
       'https://img.youtube.com/vi/7S_tz1z_5bA/hqdefault.jpg',
       'https://www.youtube.com/watch?v=7S_tz1z_5bA',
       162, 1, NOW(), u.id, c.CategoryId
FROM users u, categories c
WHERE u.username = 'user01' AND c.CategoryName = 'Cơ sở dữ liệu';

INSERT IGNORE INTO videos (VideoId, Title, Description, Poster, VideoPath, Views, Active, CreatedDate, userId, CategoryId)
SELECT 'YT_THYMELEAF',
       'Bootstrap 5 & Thiết kế giao diện Web Responsive',
       'Xây dựng giao diện hiện đại với Bootstrap 5 kết hợp Thymeleaf Layout Dialect.',
       'https://img.youtube.com/vi/4sosXZsdy-s/hqdefault.jpg',
       'https://www.youtube.com/watch?v=4sosXZsdy-s',
       87, 1, NOW(), u.id, c.CategoryId
FROM users u, categories c
WHERE u.username = 'user01' AND c.CategoryName = 'Giao diện Web';

INSERT IGNORE INTO videos (VideoId, Title, Description, Poster, VideoPath, Views, Active, CreatedDate, userId, CategoryId)
SELECT 'YT_GIT_GITHUB',
       'Git & GitHub — Quy trình quản lý mã nguồn chuyên nghiệp',
       'Hướng dẫn commit, branch, merge và làm việc nhóm hiệu quả trên GitHub.',
       'https://img.youtube.com/vi/RGOj5yH7evk/hqdefault.jpg',
       'https://www.youtube.com/watch?v=RGOj5yH7evk',
       179, 1, NOW(), u.id, c.CategoryId
FROM users u, categories c
WHERE u.username = 'user01' AND c.CategoryName = 'Công cụ & DevOps';

-- 5. Products mẫu (mỗi danh mục 2 sản phẩm riêng biệt, không trùng nhau)
INSERT INTO products (name, description, price, image_url, user_id, category_id, created_at)
SELECT 'Laptop Dell XPS 13',
       'Ultrabook mỏng nhẹ, màn hình OLED 3K, phù hợp lập trình Java/Spring.',
       28990000.00,
       'https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?w=500',
       u.id, c.CategoryId, NOW()
FROM users u, categories c
WHERE u.username = 'user01' AND c.CategoryName = 'Lập trình Java & Spring'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Laptop Dell XPS 13');

INSERT INTO products (name, description, price, image_url, user_id, category_id, created_at)
SELECT 'Sách Spring Boot & Security 7 Thực Chiến',
       'Tài liệu hướng dẫn xây dựng hệ thống Web với Spring Boot 4 và Spring Security 7.',
       350000.00,
       'https://images.unsplash.com/photo-1532012197267-da84d127e765?w=500',
       u.id, c.CategoryId, NOW()
FROM users u, categories c
WHERE u.username = 'user01' AND c.CategoryName = 'Lập trình Java & Spring'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Sách Spring Boot & Security 7 Thực Chiến');

INSERT INTO products (name, description, price, image_url, user_id, category_id, created_at)
SELECT 'Màn hình LG UltraWide 29 inch',
       'Màn hình tỷ lệ 21:9 IPS, hỗ trợ đa nhiệm chia đôi cửa sổ query SQL.',
       5490000.00,
       'https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?w=500',
       u.id, c.CategoryId, NOW()
FROM users u, categories c
WHERE u.username = 'admin' AND c.CategoryName = 'Cơ sở dữ liệu'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Màn hình LG UltraWide 29 inch');

INSERT INTO products (name, description, price, image_url, user_id, category_id, created_at)
SELECT 'Ổ cứng SSD Samsung 990 Pro 2TB',
       'Tốc độ đọc ghi NVMe PCIe 4.0 cực nhanh cho Database Server.',
       4290000.00,
       'https://images.unsplash.com/photo-1597872200969-2b65d56bd16b?w=500',
       u.id, c.CategoryId, NOW()
FROM users u, categories c
WHERE u.username = 'admin' AND c.CategoryName = 'Cơ sở dữ liệu'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Ổ cứng SSD Samsung 990 Pro 2TB');

INSERT INTO products (name, description, price, image_url, user_id, category_id, created_at)
SELECT 'Bàn phím cơ Keychron K2',
       'Bàn phím cơ không dây 75%, switch Gateron Brown, tối ưu gõ code Frontend.',
       1950000.00,
       'https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=500',
       u.id, c.CategoryId, NOW()
FROM users u, categories c
WHERE u.username = 'user01' AND c.CategoryName = 'Giao diện Web'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Bàn phím cơ Keychron K2');

INSERT INTO products (name, description, price, image_url, user_id, category_id, created_at)
SELECT 'Chuột Logitech MX Master 3S',
       'Chuột công thái học cuộn siêu mượt cho thiết kế UI/UX.',
       2490000.00,
       'https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=500',
       u.id, c.CategoryId, NOW()
FROM users u, categories c
WHERE u.username = 'user01' AND c.CategoryName = 'Giao diện Web'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Chuột Logitech MX Master 3S');

INSERT INTO products (name, description, price, image_url, user_id, category_id, created_at)
SELECT 'Tai nghe Sony WH-1000XM5',
       'Tai nghe chống ồn chủ động cao cấp, pin 30 giờ.',
       7990000.00,
       'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500',
       u.id, c.CategoryId, NOW()
FROM users u, categories c
WHERE u.username = 'admin' AND c.CategoryName = 'Công cụ & DevOps'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Tai nghe Sony WH-1000XM5');

INSERT INTO products (name, description, price, image_url, user_id, category_id, created_at)
SELECT 'Balo Laptop Công Nghệ Chống Sốc',
       'Thiết kế ngăn chống sốc 16 inch, chống thấm nước cho kỹ sư phần mềm.',
       890000.00,
       'https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=500',
       u.id, c.CategoryId, NOW()
FROM users u, categories c
WHERE u.username = 'admin' AND c.CategoryName = 'Công cụ & DevOps'
  AND NOT EXISTS (SELECT 1 FROM products WHERE name = 'Balo Laptop Công Nghệ Chống Sốc');
