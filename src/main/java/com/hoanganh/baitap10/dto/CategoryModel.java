package com.hoanganh.baitap10.dto;

import java.io.Serializable;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryModel implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer categoryid;

    @NotBlank(message = "Tên danh mục không được để trống")
    @Size(min = 2, max = 50, message = "Tên danh mục phải từ 2 đến 50 ký tự")
    private String categoryname;

    // URL ảnh online hoặc tên file ảnh hiện tại
    private String images;

    // File ảnh upload từ máy tính
    private MultipartFile imagesFile;

    @Builder.Default
    private int status = 1;

    // false = Thêm mới, true = Chỉnh sửa
    @Builder.Default
    private Boolean isEdit = false;
}
