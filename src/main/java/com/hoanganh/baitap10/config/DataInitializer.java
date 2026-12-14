package com.hoanganh.baitap10.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.hoanganh.baitap10.entity.Category;
import com.hoanganh.baitap10.entity.Product;
import com.hoanganh.baitap10.entity.Role;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.entity.Video;
import com.hoanganh.baitap10.repository.CategoryRepository;
import com.hoanganh.baitap10.repository.ProductRepository;
import com.hoanganh.baitap10.repository.RoleRepository;
import com.hoanganh.baitap10.repository.UserRepository;
import com.hoanganh.baitap10.repository.VideoRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            RoleRepository roles,
            UserRepository users,
            CategoryRepository categories,
            ProductRepository products,
            VideoRepository videos,
            PasswordEncoder encoder,
            @Value("${ADMIN_EMAIL:admin@videohub.vn}") String adminEmail,
            @Value("${ADMIN_PASSWORD:123456}") String adminPassword) {
        return args -> {
            Role userRole = roles.findByNameIgnoreCase("ROLE_USER")
                    .orElseGet(() -> roles.save(new Role("ROLE_USER")));
            Role managerRole = roles.findByNameIgnoreCase("ROLE_MANAGER")
                    .orElseGet(() -> roles.save(new Role("ROLE_MANAGER")));
            Role adminRole = roles.findByNameIgnoreCase("ROLE_ADMIN")
                    .orElseGet(() -> roles.save(new Role("ROLE_ADMIN")));

            for (User u : users.findAll()) {
                boolean changed = false;
                if (u.getRole() == null) {
                    Role mapped = switch (u.getRoleid()) {
                        case 1 -> adminRole;
                        case 2 -> managerRole;
                        default -> userRole;
                    };
                    u.setRole(mapped);
                    changed = true;
                }
                String pwd = u.getPassword();
                if (pwd != null && !pwd.startsWith("$2a$") && !pwd.startsWith("$2b$") && !pwd.startsWith("$2y$")) {
                    u.setPassword(encoder.encode(pwd));
                    changed = true;
                }
                if (changed) {
                    users.save(u);
                }
            }

            if (!users.existsByEmailIgnoreCase(adminEmail)) {
                String adminUsername = users.existsByUsername("admin") ? "admin_security" : "admin";
                User admin = User.builder()
                        .username(adminUsername)
                        .email(adminEmail.toLowerCase())
                        .fullname("System Administrator")
                        .avatar("/images/avatar.jpg")
                        .password(encoder.encode(adminPassword))
                        .roleid(1)
                        .role(adminRole)
                        .status(1)
                        .createddate(new Date())
                        .build();
                users.save(admin);
            }

            if (users.findByUsername("manager01").isEmpty() && !users.existsByEmailIgnoreCase("manager01@videohub.vn")) {
                User manager = User.builder()
                        .username("manager01")
                        .email("manager01@videohub.vn")
                        .fullname("Trần Quản Lý")
                        .avatar("/images/avatar.jpg")
                        .password(encoder.encode("123456"))
                        .roleid(2)
                        .role(managerRole)
                        .status(1)
                        .createddate(new Date())
                        .build();
                users.save(manager);
            }

            User sampleUser = users.findByUsername("user01").orElse(null);
            if (sampleUser == null && !users.existsByEmailIgnoreCase("user01@gmail.com")) {
                sampleUser = User.builder()
                        .username("user01")
                        .email("user01@gmail.com")
                        .fullname("Lê Đặng Hoàng Anh")
                        .avatar("/images/avatar.jpg")
                        .password(encoder.encode("123456"))
                        .roleid(5)
                        .role(userRole)
                        .status(1)
                        .createddate(new Date())
                        .build();
                sampleUser = users.save(sampleUser);
            }

            Category catJava = ensureCategory(categories, "Lập trình Java & Spring",
                    "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=500");
            Category catDb = ensureCategory(categories, "Cơ sở dữ liệu",
                    "https://images.unsplash.com/photo-1544383835-bda2bc66a55d?w=500");
            Category catWeb = ensureCategory(categories, "Giao diện Web",
                    "https://images.unsplash.com/photo-1507238691740-187a5b1d37b8?w=500");
            Category catDevOps = ensureCategory(categories, "Công cụ & DevOps",
                    "https://images.unsplash.com/photo-1556075798-4825dfaaf498?w=500");

            User productOwner = sampleUser != null ? sampleUser : users.findByUsername("admin").orElse(null);
            if (productOwner != null) {
                List<Category> allCategories = categories.findAll();
                int idx = 0;
                for (Product p : products.findAll()) {
                    if (p.getCategory() == null && !allCategories.isEmpty()) {
                        Category target = switch (p.getName()) {
                            case "Laptop Dell XPS 13" -> catJava;
                            case "Màn hình LG UltraWide 29 inch" -> catDb;
                            case "Bàn phím cơ Keychron K2" -> catWeb;
                            case "Tai nghe Sony WH-1000XM5" -> catDevOps;
                            default -> allCategories.get(idx++ % allCategories.size());
                        };
                        p.setCategory(target);
                        products.save(p);
                    }
                }

                ensureProduct(products, "Laptop Dell XPS 13",
                        "Ultrabook mỏng nhẹ, màn hình OLED 3K, phù hợp lập trình Java/Spring.",
                        new BigDecimal("28990000"),
                        "https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?w=500",
                        productOwner, catJava);
                ensureProduct(products, "Sách Spring Boot & Security 7 Thực Chiến",
                        "Tài liệu hướng dẫn xây dựng hệ thống Web với Spring Boot 4 và Spring Security 7.",
                        new BigDecimal("350000"),
                        "https://images.unsplash.com/photo-1532012197267-da84d127e765?w=500",
                        productOwner, catJava);

                ensureProduct(products, "Màn hình LG UltraWide 29 inch",
                        "Màn hình tỷ lệ 21:9 IPS, hỗ trợ đa nhiệm chia đôi cửa sổ query SQL.",
                        new BigDecimal("5490000"),
                        "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?w=500",
                        productOwner, catDb);
                ensureProduct(products, "Ổ cứng SSD Samsung 990 Pro 2TB",
                        "Tốc độ đọc ghi NVMe PCIe 4.0 cực nhanh cho Database Server.",
                        new BigDecimal("4290000"),
                        "https://images.unsplash.com/photo-1597872200969-2b65d56bd16b?w=500",
                        productOwner, catDb);

                ensureProduct(products, "Bàn phím cơ Keychron K2",
                        "Bàn phím cơ không dây 75%, switch Gateron Brown, tối ưu gõ code Frontend.",
                        new BigDecimal("1950000"),
                        "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=500",
                        productOwner, catWeb);
                ensureProduct(products, "Chuột Logitech MX Master 3S",
                        "Chuột công thái học cuộn siêu mượt cho thiết kế UI/UX.",
                        new BigDecimal("2490000"),
                        "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=500",
                        productOwner, catWeb);

                ensureProduct(products, "Tai nghe Sony WH-1000XM5",
                        "Tai nghe chống ồn chủ động cao cấp, pin 30 giờ.",
                        new BigDecimal("7990000"),
                        "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500",
                        productOwner, catDevOps);
                ensureProduct(products, "Balo Laptop Công Nghệ Chống Sốc",
                        "Thiết kế ngăn chống sốc 16 inch, chống thấm nước cho kỹ sư phần mềm.",
                        new BigDecimal("890000"),
                        "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=500",
                        productOwner, catDevOps);

                for (Category c : allCategories) {
                    if (products.countByCategoryCategoryid(c.getCategoryid()) == 0) {
                        ensureProduct(products, "Sản phẩm nổi bật - " + c.getCategoryname(),
                                "Sản phẩm mẫu thuộc danh mục " + c.getCategoryname(),
                                new BigDecimal("1250000"),
                                "https://images.unsplash.com/photo-1526738549149-8e07eca6c147?w=500",
                                productOwner, c);
                    }
                }
            }

            User videoOwner = sampleUser != null ? sampleUser : users.findByUsername("admin").orElse(null);
            if (videoOwner != null) {
                long now = System.currentTimeMillis();
                seedYoutubeVideo(videos, "YT_SPRING_BOOT",
                        "Spring Boot Full Course — Xây dựng ứng dụng Web hiện đại",
                        "Hướng dẫn toàn diện Spring Boot, JPA, REST API và kiến trúc MVC.",
                        "https://www.youtube.com/watch?v=9SGDpanrc8U", 128, videoOwner, new Date(now - 6000));
                seedYoutubeVideo(videos, "YT_SPRING_SEC",
                        "Spring Security — Xác thực & Phân quyền chuyên sâu",
                        "Tìm hiểu SecurityFilterChain, UserDetailsService, BCrypt và phân quyền theo Role.",
                        "https://www.youtube.com/watch?v=b9O9NI-fw3o", 95, videoOwner, new Date(now - 5000));
                seedYoutubeVideo(videos, "YT_JAVA_21",
                        "Java & Lập trình hướng đối tượng thực chiến",
                        "Nền tảng Java Core, OOP, Collections và Stream API cho dự án Spring Boot.",
                        "https://www.youtube.com/watch?v=eIrMbAQSU34", 214, videoOwner, new Date(now - 4000));
                seedYoutubeVideo(videos, "YT_MYSQL_JPA",
                        "Thiết kế CSDL MySQL & Spring Data JPA",
                        "Thực hành thiết kế quan hệ 1-N, truy vấn JPQL và tối ưu Hibernate.",
                        "https://www.youtube.com/watch?v=7S_tz1z_5bA", 162, videoOwner, new Date(now - 3000));
                seedYoutubeVideo(videos, "YT_THYMELEAF",
                        "Bootstrap 5 & Thiết kế giao diện Web Responsive",
                        "Xây dựng giao diện hiện đại với Bootstrap 5 kết hợp Thymeleaf Layout Dialect.",
                        "https://www.youtube.com/watch?v=4sosXZsdy-s", 87, videoOwner, new Date(now - 2000));
                seedYoutubeVideo(videos, "YT_GIT_GITHUB",
                        "Git & GitHub — Quy trình quản lý mã nguồn chuyên nghiệp",
                        "Hướng dẫn commit, branch, merge và làm việc nhóm hiệu quả trên GitHub.",
                        "https://www.youtube.com/watch?v=RGOj5yH7evk", 179, videoOwner, new Date(now - 1000));
            }
        };
    }

    private void seedYoutubeVideo(
            VideoRepository videos,
            String videoId,
            String title,
            String description,
            String youtubeUrl,
            int views,
            User owner,
            Date createdDate) {
        if (!videos.existsById(videoId)) {
            Video v = Video.builder()
                    .videoId(videoId)
                    .title(title)
                    .description(description)
                    .videoPath(youtubeUrl)
                    .views(views)
                    .active(1)
                    .createdDate(createdDate)
                    .user(owner)
                    .build();
            v.setPoster(v.getYoutubeThumbnailUrl());
            videos.save(v);
        }
    }

    private Category ensureCategory(CategoryRepository categories, String name, String imageUrl) {
        return categories.findByCategoryname(name).orElseGet(() -> categories.save(Category.builder()
                .categoryname(name)
                .images(imageUrl)
                .status(1)
                .build()));
    }

    private void ensureProduct(
            ProductRepository products,
            String name,
            String description,
            BigDecimal price,
            String imageUrl,
            User owner,
            Category category) {
        if (products.searchByCategoryAndKeyword(null, name, org.springframework.data.domain.PageRequest.of(0, 1))
                .getContent().stream().noneMatch(p -> name.equalsIgnoreCase(p.getName()))) {
            products.save(Product.builder()
                    .name(name)
                    .description(description)
                    .price(price)
                    .imageUrl(imageUrl)
                    .user(owner)
                    .category(category)
                    .createdAt(LocalDateTime.now())
                    .build());
        }
    }
}
