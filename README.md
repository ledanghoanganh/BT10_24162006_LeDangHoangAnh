# BT9_P2_24162006_LeDangHoangAnh — VideoHub (Spring Boot 4 + Spring Security 7 + MapStruct + Thymeleaf Layout Dialect)

- **Sinh viên thực hiện:** Lê Đặng Hoàng Anh — MSSV: `24162006`
- **Công nghệ chính:**
  - Spring Boot `4.2.0` · Java `21`
  - Spring Security `7` (`CustomUserDetails`, `DaoAuthenticationProvider`, `AuthenticationManager`, `maximumSessions(1)`)
  - Spring Data JPA / Hibernate · MySQL (chạy thật) · H2 in-memory (kiểm thử tự động)
  - MapStruct `1.6.3` (`UserMapper`, `ProductMapper`) + Lombok
  - Thymeleaf + Thymeleaf Layout Dialect (`layout:decorate`) + `thymeleaf-extras-springsecurity6`
  - Cloudinary SDK (upload/xóa ảnh sản phẩm & avatar) · Spring Mail (OTP)

---

## 1. Tổng quan chức năng

- **Custom Login (`username` hoặc `email`):** Đăng nhập linh hoạt bằng `username` hoặc `email`, sử dụng `CustomUserDetails` hiển thị trực tiếp **Avatar**, **Họ tên (`fullName`)**, **Username**, **Email** và **Role** trên `header.html` thông qua `#authentication.principal`.
- **Xác thực OTP lưu Database (`OtpToken`):** Đăng ký tài khoản (`/register`), gửi OTP 6 số hash BCrypt qua email (hết hạn 5 phút, tối đa 5 lần thử), xác nhận OTP (`/verify-otp`), gửi lại OTP (`/resend-register-otp`), và quên mật khẩu (`/forgot-password` → `/reset-password`).
- **Quản lý Sản phẩm (`Product`):** Quan hệ `1 User - N Product`, CRUD đầy đủ, tìm kiếm & phân trang (`/products`), upload & xóa ảnh trên Cloudinary, phân quyền chỉnh sửa/xóa theo chủ sở hữu hoặc `ROLE_ADMIN`/`ROLE_MANAGER`.
- **Thống kê & Quản lý User:** Đếm tổng số User & Product trên Trang chủ (`/home`) và Dashboard (`/admin/dashboard`), đồng thời hiển thị số lượng Product của từng User trong bảng Quản lý Người dùng (`/admin/users`).
- **Bảo toàn toàn bộ tính năng VideoHub:** Quản lý Category, Video, User, Profile cá nhân, đa ngôn ngữ `VI | EN`.

---

## 2. Thông tin tài khoản test

> Form `/login` hỗ trợ đăng nhập bằng **Username hoặc Email** (`name="username"`).

| Loại tài khoản | Username | Email | Mật khẩu | Vai trò |
| :--- | :--- | :--- | :--- | :--- |
| **Admin mẫu** | `admin` | `admin@videohub.vn` | `123456` | `ROLE_ADMIN` |
| **Manager mẫu** | `manager01` | `manager01@videohub.vn` | `123456` | `ROLE_MANAGER` |
| **User mẫu** | `user01` | `user01@gmail.com` | `123456` | `ROLE_USER` |
| **Tài khoản mới** | Tự đăng ký tại `/register` | Email của bạn | Tự đặt | `ROLE_USER` (cần xác thực OTP) |

> Trang `/login` có sẵn các nút **Tài khoản test nhanh** ngay dưới dòng *"Chưa có tài khoản? Đăng ký ngay"* — bấm vào để tự động điền Username/Email và Mật khẩu.

---

## 3. Hướng dẫn cấu hình, import Database & chạy ứng dụng

1. *(Tùy chọn cho người chấm điểm)* Import cấu trúc bảng và dữ liệu mẫu vào MySQL bằng 2 file trong thư mục `database/`:
   - Chạy `database/schema.sql` để tạo database `BanHang` và các bảng (`roles`, `users`, `categories`, `videos`, `products`, `otp_tokens`).
   - Chạy `database/seed_data.sql` để nạp sẵn tài khoản mẫu (`admin`, `manager01`, `user01`), danh mục, video YouTube và sản phẩm mẫu.
2. Tạo file `.env` từ `.env.example` (ngang cấp `pom.xml`) và cấu hình `DB_URL`, `DB_USER`, `DB_PASSWORD`, `SMTP_*`, `CLOUDINARY_*`.
2. Chạy ứng dụng:
   ```bash
   mvn spring-boot:run
   ```
   Hoặc chạy class `com.hoanganh.baitap9.Baitap9Application` trong IDE.
3. Truy cập:
   - Đăng nhập: `http://localhost:8080/login`
   - Trang chủ: `http://localhost:8080/home`
   - Quản lý Sản phẩm: `http://localhost:8080/products`
   - Dashboard Admin: `http://localhost:8080/admin/dashboard`

---

## 4. Hướng dẫn kiểm thử

### Kiểm thử tự động (H2 in-memory, không cần MySQL)
```bash
mvn clean test
```
Bao gồm 3 bộ test:
- `Baitap9ApplicationTests`: Kiểm tra khởi động context Spring Boot.
- `SecurityLoginTests`: Kiểm tra seed dữ liệu (`admin`, `user01`, `Product` mẫu), Custom Login bằng `username` và `email`, hiển thị `fullName`/`avatar`/`email`/`role` trên `header.html`, phân quyền `ROLE_ADMIN`/`ROLE_USER`, và `POST /logout`.
- `ProductAndOtpTests`: Kiểm tra `OtpService` (hash BCrypt, giới hạn 5 lần thử, dùng 1 lần), `ProductService` + `ProductMapper` + `ProductController` (CRUD, tìm kiếm, phân trang, đếm tổng Product & số Product theo từng User).
