package com.hoanganh.baitap10.service;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.hoanganh.baitap10.dto.CloudinaryUploadResult;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    @Value("${app.cloudinary.cloud-name:}")
    private String cloudName;

    public String uploadAvatar(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("File tải lên phải là định dạng hình ảnh (JPG, PNG, GIF, WEBP)!");
        }

        if (file.getSize() > 5L * 1024 * 1024) {
            throw new IllegalArgumentException("Dung lượng file ảnh đại diện không được vượt quá 5MB!");
        }

        if (cloudName == null || cloudName.isBlank()) {
            throw new IllegalStateException(
                    "Chưa cấu hình CLOUDINARY_NAME, CLOUDINARY_API_KEY, CLOUDINARY_API_SECRET trong file .env!");
        }

        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap("folder", "banhang/avatars", "resource_type", "image", "overwrite", true));
            String secureUrl = (String) result.get("secure_url");
            log.info("[CLOUDINARY] Upload thành công: {}", secureUrl);
            return secureUrl;
        } catch (Exception e) {
            log.error("[CLOUDINARY] Lỗi upload ảnh: {}", e.getMessage(), e);
            throw new RuntimeException("Không thể tải ảnh lên Cloudinary: " + e.getMessage(), e);
        }
    }

    public CloudinaryUploadResult uploadProductImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Chưa chọn ảnh sản phẩm!");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Chỉ cho phép file hình ảnh (JPG, PNG, GIF, WEBP)!");
        }
        if (file.getSize() > 10L * 1024 * 1024) {
            throw new IllegalArgumentException("Dung lượng ảnh sản phẩm không được vượt quá 10MB!");
        }
        if (cloudName == null || cloudName.isBlank()) {
            throw new IllegalStateException(
                    "Chưa cấu hình CLOUDINARY_NAME, CLOUDINARY_API_KEY, CLOUDINARY_API_SECRET trong file .env!");
        }
        try {
            @SuppressWarnings("unchecked")
            Map<String, Object> result = (Map<String, Object>) cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap("folder", "banhang/products", "resource_type", "image"));
            return new CloudinaryUploadResult(
                    String.valueOf(result.get("secure_url")),
                    String.valueOf(result.get("public_id")));
        } catch (Exception e) {
            log.error("[CLOUDINARY] Lỗi upload ảnh sản phẩm: {}", e.getMessage(), e);
            throw new RuntimeException("Upload Cloudinary thất bại: " + e.getMessage(), e);
        }
    }

    public void deleteImage(String publicId) {
        if (publicId == null || publicId.isBlank() || cloudName == null || cloudName.isBlank()) {
            return;
        }
        try {
            cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", "image"));
        } catch (Exception e) {
            log.warn("[CLOUDINARY] Không thể xóa ảnh {}: {}", publicId, e.getMessage());
        }
    }
}
