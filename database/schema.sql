-- ============================================================================
-- SCHEMA CƠ SỞ DỮ LIỆU VIDEOHUB (MySQL 8+)
-- Dự án: BT10_24162006_LeDangHoangAnh
-- ============================================================================

CREATE DATABASE IF NOT EXISTS BanHang
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE BanHang;

-- 1. Bảng roles
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(30) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_roles_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Bảng users
CREATE TABLE IF NOT EXISTS users (
    id INT NOT NULL AUTO_INCREMENT,
    email VARCHAR(255) NULL,
    username VARCHAR(255) NOT NULL,
    fullname VARCHAR(255) NULL,
    password VARCHAR(255) NOT NULL,
    avatar VARCHAR(255) NULL,
    roleid INT NULL,
    phone VARCHAR(50) NULL,
    createddate DATETIME(6) NULL,
    status INT NULL,
    role_id BIGINT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Bảng categories
CREATE TABLE IF NOT EXISTS categories (
    CategoryId INT NOT NULL AUTO_INCREMENT,
    CategoryName NVARCHAR(50) NOT NULL,
    Images NVARCHAR(500) NULL,
    Status INT NULL,
    PRIMARY KEY (CategoryId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Bảng videos
CREATE TABLE IF NOT EXISTS videos (
    VideoId VARCHAR(50) NOT NULL,
    Title VARCHAR(500) NOT NULL,
    Description VARCHAR(1000) NULL,
    Poster VARCHAR(500) NULL,
    VideoPath VARCHAR(500) NULL,
    Views INT NULL DEFAULT 0,
    Active INT NULL DEFAULT 1,
    CreatedDate DATETIME(6) NULL,
    userId INT NOT NULL,
    CategoryId INT NULL,
    PRIMARY KEY (VideoId),
    CONSTRAINT fk_videos_user FOREIGN KEY (userId) REFERENCES users (id),
    CONSTRAINT fk_videos_category FOREIGN KEY (CategoryId) REFERENCES categories (CategoryId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 5. Bảng products (1 User - N Product)
CREATE TABLE IF NOT EXISTS products (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(2000) NULL,
    price DECIMAL(18,2) NOT NULL,
    image_url VARCHAR(1000) NULL,
    user_id INT NOT NULL,
    category_id INT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_products_name (name),
    CONSTRAINT fk_products_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (CategoryId)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 6. Bảng otp_tokens (Lưu OTP hash BCrypt cho Register & Forgot Password)
CREATE TABLE IF NOT EXISTS otp_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(150) NOT NULL,
    otp_hash VARCHAR(100) NOT NULL,
    type VARCHAR(30) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    attempts INT NOT NULL DEFAULT 0,
    used BIT(1) NOT NULL DEFAULT b'0',
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_otp_email_type (email, type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 7. Bảng jwt_tokens (Quản lý Access Token & Refresh Token, Revoke & Rotation)
CREATE TABLE IF NOT EXISTS jwt_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    jti VARCHAR(64) NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    token_type VARCHAR(20) NOT NULL,
    family_id VARCHAR(64) NOT NULL,
    user_id INT NOT NULL,
    issued_at DATETIME(6) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    revoked BIT(1) NOT NULL DEFAULT b'0',
    revoked_at DATETIME(6) NULL,
    revoke_reason VARCHAR(120) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_jwt_tokens_jti UNIQUE (jti),
    CONSTRAINT uk_jwt_tokens_hash UNIQUE (token_hash),
    INDEX idx_jwt_tokens_user_type (user_id, token_type),
    INDEX idx_jwt_tokens_family (family_id),
    CONSTRAINT fk_jwt_tokens_user FOREIGN KEY (user_id) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
