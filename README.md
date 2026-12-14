# BT10 — VideoHub & Nimbus JOSE + JWT Portal

Dự án Bài tập 10 môn **Lập trình Web (WEPR330479 — HCMUTE)**, phát triển trên nền tảng **VideoHub** (`com.hoanganh.baitap10`) kết hợp **Stateless JWT Authentication** bằng thư viện **Nimbus JOSE + JWT** (`com.nimbusds:nimbus-jose-jwt`) theo chuẩn RFC 7519, kèm **quản lý Refresh Token & Revoke Token lưu Database (`jwt_tokens`)**.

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

### A. Nimbus JOSE + JWT & Quản lý Token trong Database (Bài tập 10)
- **Ký & xác thực JWT (`JwtService`):** Tạo và kiểm tra chữ ký HS256 bằng `SignedJWT`, `MACSigner`, `MACVerifier` (Nimbus), nhúng `jti`, `token_type` (`ACCESS` / `REFRESH`), `uid`, `email`, `fullName`, `role`.
- **Quản lý Token trong Database (`jwt_tokens` / `UserToken` / `TokenManagementService`):**
  - Lưu hash SHA-256 (`token_hash`), `jti`, `token_type`, `family_id`, `issued_at`, `expires_at`, `revoked`, `revoked_at`, `revoke_reason` khi đăng nhập.
  - **Access + Refresh Token Rotation:** Khi gọi `POST /auth/refresh`, hệ thống xác thực Refresh Token trong DB, thu hồi cặp token cũ (`REFRESH_ROTATED`) và cấp cặp Access + Refresh Token mới trong cùng `family_id`.
  - **Phát hiện dùng lại Refresh Token (Reuse Detection):** Nếu một Refresh Token đã bị thu hồi được gửi lại, toàn bộ chuỗi token thuộc `family_id` đó lập tức bị thu hồi (`REUSE_DETECTED`) và trả `401`.
  - **Thu hồi Token (Revoke):** Hỗ trợ thu hồi theo token hiện tại (`/auth/revoke`, `/auth/logout`), thu hồi từng token theo ID (`/users/tokens/{id}/revoke`) hoặc thu hồi toàn bộ phiên (`/users/tokens/revoke-all`).
- **Filter bảo mật (`JwtAuthenticationFilter`):** `OncePerRequestFilter` đọc `Authorization: Bearer <token>`, kiểm tra `token_type == ACCESS`, xác thực chữ ký Nimbus và đối chiếu trạng thái chưa thu hồi trong bảng `jwt_tokens`.
- **Xử lý lỗi chuẩn RFC 7807 (`GlobalExceptionHandler`):** Trả JSON `ProblemDetail` cho các lỗi JWT (`JwtSignatureException`, `JwtExpiredException`, `JwtMalformedException`, `JwtRevokedException` -> `401`) và Security (`BadCredentialsException` -> `401`, `AccountStatusException` / `AccessDeniedException` -> `403`, trùng email/username -> `409`).
- **Giao diện JWT Portal (`/jwt-login`, `/user/profile`):**
  - Trang đăng nhập / đăng ký JWT qua AJAX (`POST /auth/login`, `POST /auth/signup`) có nút điền nhanh tài khoản mẫu.
  - Trang **JWT Profile & Token Manager** (`/user/profile`) hiển thị thông tin từ `GET /users/me`, tô màu 3 phần `Header.Payload.Signature`, `jti`, Refresh Token, đếm ngược thời gian hết hạn, nút **Làm mới Token**, bảng **Quản lý Token trong Database** (`GET /users/tokens` + nút thu hồi từng dòng / thu hồi tất cả) và danh sách người dùng (`GET /users/`).

| Method | Endpoint | Mô tả | Xác thực |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/signup` | Đăng ký tài khoản mới (BCrypt, kích hoạt ngay) | Công khai |
| `POST` | `/auth/login` | Đăng nhập bằng `email` hoặc `username`, trả `{ token, refreshToken, expiresIn, refreshExpiresIn, tokenType }` | Công khai |
| `POST` | `/auth/refresh` | Xoay vòng Refresh Token trong DB, trả cặp Access + Refresh Token mới | Công khai (cần `refreshToken`) |
| `POST` | `/auth/revoke` (hoặc `/auth/logout`) | Thu hồi Access Token & Refresh Token tương ứng trong DB | Bearer / Body |
| `GET` | `/users/me` | Lấy thông tin người dùng hiện tại từ JWT | `Bearer <accessToken>` |
| `GET` | `/users/` | Lấy danh sách toàn bộ người dùng | `Bearer <accessToken>` |
| `GET` | `/users/tokens` | Lấy danh sách Access/Refresh Token của người dùng trong DB | `Bearer <accessToken>` |
| `POST` | `/users/tokens/{id}/revoke` | Thu hồi 1 token cụ thể theo ID trong DB | `Bearer <accessToken>` |
| `POST` | `/users/tokens/revoke-all` | Thu hồi toàn bộ token đang hoạt động của người dùng | `Bearer <accessToken>` |
| `GET` | `/jwt-login` | Giao diện đăng nhập / đăng ký JWT (AJAX) | Công khai |
| `GET` | `/user/profile` | Giao diện hồ sơ, Nimbus Inspector & Quản lý Token DB | Công khai (AJAX gọi API có JWT) |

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
   - *(Tùy chọn)* Có thể ghi đè `JWT_SECRET_KEY`, `JWT_EXPIRATION_TIME` (mặc định 1 giờ = `3600000` ms) và `JWT_REFRESH_EXPIRATION_TIME` (mặc định 7 ngày = `604800000` ms).
3. *(Tùy chọn)* Import schema và dữ liệu mẫu vào MySQL bằng `database/schema.sql` (đã có bảng `jwt_tokens`) và `database/seed_data.sql` (hoặc để Hibernate + `DataInitializer` tự tạo bảng và seed dữ liệu mẫu khi khởi động).
4. Chạy class `com.hoanganh.baitap10.Baitap10Application` trong IntelliJ (hoặc chạy `mvn spring-boot:run`).
5. Truy cập:
   - Trang chủ VideoHub: `http://localhost:8080/home`
   - JWT Auth Portal: `http://localhost:8080/jwt-login`
   - JWT Profile & Token Manager: `http://localhost:8080/user/profile`
   - Đăng nhập Session: `http://localhost:8080/login`

### Ví dụ gọi API nhanh bằng `curl` / Postman
```bash
# 1. Đăng nhập lấy Access Token + Refresh Token
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"user01@gmail.com\",\"password\":\"123456\"}"

# 2. Gọi API bảo vệ với Bearer Access Token
curl http://localhost:8080/users/me \
  -H "Authorization: Bearer <ACCESS_TOKEN>"

# 3. Làm mới cặp token (Refresh Token Rotation)
curl -X POST http://localhost:8080/auth/refresh \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\":\"<REFRESH_TOKEN>\"}"

# 4. Thu hồi token trong Database
curl -X POST http://localhost:8080/auth/revoke \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d "{\"refreshToken\":\"<REFRESH_TOKEN>\"}"
```

---

## 4. Kiểm thử tự động (H2 in-memory)

```bash
mvn clean test
```

Bao gồm các bộ test trong `src/test/java/com/hoanganh/baitap10/`:
- `JwtServiceTest`: Kiểm tra tạo/xác thực `ACCESS`/`REFRESH` token Nimbus HS256, `jti`, `token_type`, lỗi sai chữ ký, hết hạn, sai định dạng, khác user.
- `JwtApiSecurityTests`: Kiểm tra toàn bộ vòng đời `/auth/signup`, `/auth/login`, `/users/me`, `/users/`, `/users/tokens`, xoay vòng `/auth/refresh` + phát hiện reuse token, thu hồi `/auth/revoke` trong DB và render `/jwt-login`, `/user/profile`.
- `Baitap10ApplicationTests`, `SecurityLoginTests`, `ProductAndOtpTests`, `VideoYoutubeTests`: Kiểm tra các chức năng nền của VideoHub.
