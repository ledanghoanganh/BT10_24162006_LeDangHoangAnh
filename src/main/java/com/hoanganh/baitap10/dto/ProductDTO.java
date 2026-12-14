package com.hoanganh.baitap10.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDTO {
    private Long id;

    @NotBlank(message = "Tên sản phẩm không được để trống")
    private String name;

    private String description;

    @NotNull(message = "Giá không được để trống")
    @DecimalMin(value = "0.0", message = "Giá phải >= 0")
    private BigDecimal price;

    private String imageUrl;

    private Integer userId;

    private String username;

    private String userFullName;

    private Integer categoryId;

    private String categoryName;

    private MultipartFile image;

    private LocalDateTime createdAt;

    public String getDisplayImageUrl() {
        if (imageUrl == null || imageUrl.isBlank()) {
            return null;
        }
        int idx = imageUrl.indexOf('|');
        return idx >= 0 ? imageUrl.substring(0, idx) : imageUrl;
    }
}
