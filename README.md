# BT10 — VideoHub & Nimbus JOSE + JWT Portal

Dự án Bài tập 10 môn **Lập trình Web (WEPR330479 — HCMUTE)**, phát triển trên nền tảng **VideoHub** (`com.hoanganh.baitap10`) kết hợp **Stateless JWT Authentication** bằng thư viện **Nimbus JOSE + JWT** (`com.nimbusds:nimbus-jose-jwt`) theo chuẩn RFC 7519.

- **Sinh viên thực hiện:** Lê Đặng Hoàng Anh — MSSV: `24162006`
- **Package gốc:** `com.hoanganh.baitap10`
- **Công nghệ chính:**
  - Java `21` · Spring Boot `4.2.0`
  - Spring Security `7` (Dual SecurityFilterChain: Stateless JWT API + Session/Form Login)
  - **Nimbus JOSE + JWT `9.37.3`** (HS256 — thay thế JJWT)
  - Spring Data JPA / Hibernate · MySQL (chạy thực tế) · H2 in-memory (kiểm thử tự động)
  - MapStruct `1.6.3` + Lombok
  - Thymeleaf + Thymeleaf Layout Dialect + `thymeleaf-extras-springsecurity6` + Bootstrap `5.3.3`
  - Giao diện đồng nhất **Light Glassmorphism + Trust Blue (`#2563EB`)** (`ui-ux-pro-max`)
  - Cloudinary SDK (upload ảnh) · Spring Mail (OTP)

---

## 1. Tính năng tích hợp

### A. Nimbus JOSE + JWT & Stateless APIs (Bài tập 10)
- **Ký & xác thực JWT (`JwtService`):** Tạo và kiểm tra chữ ký HS256 bằng `SignedJWT`, `MACSigner`, `MACVerifier` (Nimbus), nhúng thêm các claim `uid`, `email`, `fullName`, `role`.
- **Filter bảo mật (`JwtAuthenticationFilter`):** `OncePerRequestFilter` đọc header `Authorization: Bearer <token>`, xác thực và gán `SecurityContextHolder`.
- **Xử lý lỗi chuẩn RFC 7807 (`GlobalExceptionHandler`):** Trả JSON `ProblemDetail` cho các lỗi JWT (`JwtSignatureException`, `JwtExpiredException`, `JwtMalformedException` -> `401`) và Security (`BadCredentialsException` -> `401`, `AccountStatusException` / `AccessDeniedException` -> `403`, trùng email/username -> `409`).
- **Giao diện JWT Portal (`/jwt-login`, `/user/profile`):**
  - Trang đăng nhập / đăng ký JWT qua AJAX (`POST /auth/login`, `POST /auth/signup`) có nút điền nhanh tài khoản mẫu.
  - Trang **JWT Profile & Nimbus Inspector** (`/user/profile`) hiển thị thông tin từ `GET /users/me`, tô màu 3 phần `Header.Payload.Signature`, giải mã claim, đếm ngược thời gian hết hạn theo thời gian thực, sao chép token và xem danh sách người dùng (`GET /users/`).

| Method | Endpoint | Mô tả | Xác thực |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/signup` | Đăng ký tài khoản mới (BCrypt, kích hoạt ngay) | Công khai |
| `POST` | `/auth/login` | Đăng nhập bằng `email` hoặc `username`, trả `{ token, expiresIn }` | Công khai |
| `GET` | `/users/me` | Lấy thông tin người dùng hiện tại từ JWT | `Bearer <token>` |
| `GET` | `/users/` | Lấy danh sách toàn bộ người dùng | `Bearer <token>` |
| `GET` | `/jwt-login` | Giao diện đăng nhập / đăng ký JWT (AJAX) | Công khai |
| `GET` | `/user/profile` | Giao diện hồ sơ & Nimbus JWT Token Inspector | Công khai (AJAX gọi API có JWT) |

### B. Hệ thống VideoHub gốc
- Đăng nhập Form/Session bằng `username` hoặc `email` (`/login`), quên mật khẩu & xác thực OTP qua Email (`/register`, `/verify-otp`, `/forgot-password`, `/reset-password`).
- Quản lý Sản phẩm (`/products`), Video YouTube (`/video`, `/video/upload`), Danh mục (`/admin/categories`), Người dùng (`/admin/users`), Dashboard (`/admin/dashboard`) và đa ngôn ngữ `VI | EN`.

---

## 2. Tài khoản test nhanh

| Loại tài khoản | Username | Email | Mật khẩu | Vai trò |
| :--- | :--- | :--- | :--- | :--- |
| **Admin** | `admin` | `admin@videohub.vn` | `123456` | `ROLE_ADMIN` |
| **Manager** | `manager01` | `manager01@videohub.vn` | `123456` | `ROLE_MANAGER` |
| **User** | `user01` | `user01@gmail.com` | `123456` | `ROLE_USER` |

---

## 3. Cấu hình & Chạy ứng dụng (IntelliJ Ultimate)

1. Mở thư mục `BT10` bằng **IntelliJ IDEA Ultimate** và chọn **Reload All Maven Projects**.
2. Kiểm tra hoặc tạo file `.env` từ `.env.example` (ngang cấp `pom.xml`):
   - Điền thông tin MySQL: `DB_URL`, `DB_USER`, `DB_PASSWORD`.
   - *(Tùy chọn)* Điền `SMTP_*` và `CLOUDINARY_*` nếu dùng gửi email OTP / upload ảnh Cloudinary.
   - *(Tùy chọn)* Có thể ghi đè `JWT_SECRET_KEY` và `JWT_EXPIRATION_TIME` (mặc định đã cấu hình sẵn trong `application.properties`).
3. *(Tùy chọn)* Import schema và dữ liệu mẫu vào MySQL bằng `database/schema.sql` và `database/seed_data.sql` (hoặc để Hibernate + `DataInitializer` tự tạo và seed dữ liệu mẫu khi khởi động).
4. Chạy class `com.hoanganh.baitap10.Baitap10Application` trong IntelliJ (hoặc chạy `mvn spring-boot:run`).
5. Truy cập:
   - Trang chủ VideoHub: `http://localhost:8080/home`
   - JWT Auth Portal: `http://localhost:8080/jwt-login`
   - JWT Profile & Inspector: `http://localhost:8080/user/profile`
   - Đăng nhập Session: `http://localhost:8080/login`

### Ví dụ gọi API nhanh bằng `curl` / Postman
```bash
# 1. Đăng nhập lấy JWT
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"user01@gmail.com\",\"password\":\"123456\"}"

# 2. Gọi API bảo vệ với Bearer Token
curl http://localhost:8080/users/me \
  -H "Authorization: Bearer <TOKEN_NHAN_DUOC>"
```

---

## 4. Kiểm thử tự động (H2 in-memory)

```bash
mvn clean test
```

Bao gồm các bộ test trong `src/test/java/com/hoanganh/baitap10/`:
- `JwtServiceTest`: Kiểm tra tạo/xác thực token Nimbus HS256, lỗi sai chữ ký, hết hạn, sai định dạng, khác user.
- `JwtApiSecurityTests`: Kiểm tra tích hợp `/auth/signup`, `/auth/login`, `/users/me`, `/users/`, trả `401` khi thiếu/sai token và render `/jwt-login`, `/user/profile`.
- `Baitap10ApplicationTests`, `SecurityLoginTests`, `ProductAndOtpTests`, `VideoYoutubeTests`: Kiểm tra các chức năng nền của VideoHub.
