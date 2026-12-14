package com.hoanganh.baitap10.service;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import com.hoanganh.baitap10.dto.ProductDTO;

public interface IProductService {
    Page<ProductDTO> findAll(String keyword, int page, int size);

    Page<ProductDTO> findAll(String keyword, Integer categoryId, int page, int size);

    Page<ProductDTO> findByUserId(Integer userId, int page, int size);

    ProductDTO findById(Long id);

    ProductDTO create(ProductDTO dto, MultipartFile image, Integer ownerUserId);

    ProductDTO update(Long id, ProductDTO dto, MultipartFile image);

    void delete(Long id);

    long countProducts();

    long countByUser(Integer userId);
}
