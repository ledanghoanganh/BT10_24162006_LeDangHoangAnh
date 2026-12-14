package com.hoanganh.baitap10.service.impl;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hoanganh.baitap10.dto.CloudinaryUploadResult;
import com.hoanganh.baitap10.dto.ProductDTO;
import com.hoanganh.baitap10.entity.Category;
import com.hoanganh.baitap10.entity.Product;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.mapper.ProductMapper;
import com.hoanganh.baitap10.repository.CategoryRepository;
import com.hoanganh.baitap10.repository.ProductRepository;
import com.hoanganh.baitap10.repository.UserRepository;
import com.hoanganh.baitap10.service.CloudinaryService;
import com.hoanganh.baitap10.service.IProductService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements IProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final CloudinaryService cloudinaryService;

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> findAll(String keyword, int page, int size) {
        return findAll(keyword, null, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> findAll(String keyword, Integer categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.max(size, 1),
                Sort.by(Sort.Direction.DESC, "id"));
        String kw = (keyword == null) ? "" : keyword.trim();
        return productRepository.searchByCategoryAndKeyword(categoryId, kw, pageable).map(productMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> findByUserId(Integer userId, int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.max(size, 1),
                Sort.by(Sort.Direction.DESC, "id"));
        return productRepository.findByUserId(userId, pageable).map(productMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductDTO findById(Long id) {
        Product product = productRepository.findByIdWithUser(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm #" + id));
        return productMapper.toDto(product);
    }

    @Override
    @Transactional
    public ProductDTO create(ProductDTO dto, MultipartFile image, Integer ownerUserId) {
        User owner = userRepository.findById(ownerUserId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng #" + ownerUserId));

        Product product = productMapper.toEntity(dto);
        product.setUser(owner);
        product.setCreatedAt(LocalDateTime.now());
        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId()).orElse(null);
            product.setCategory(category);
        }

        if (image != null && !image.isEmpty()) {
            CloudinaryUploadResult r = cloudinaryService.uploadProductImage(image);
            product.setImageUrl(r.url() + "|" + r.publicId());
        } else if (dto.getImageUrl() != null && !dto.getImageUrl().isBlank()) {
            product.setImageUrl(dto.getImageUrl().trim());
        }

        return productMapper.toDto(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductDTO update(Long id, ProductDTO dto, MultipartFile image) {
        Product product = productRepository.findByIdWithUser(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm #" + id));

        product.setName(dto.getName().trim());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice());
        if (dto.getCategoryId() != null) {
            product.setCategory(categoryRepository.findById(dto.getCategoryId()).orElse(null));
        } else {
            product.setCategory(null);
        }

        if (image != null && !image.isEmpty()) {
            String old = product.getImageUrl();
            if (old != null && old.contains("|")) {
                cloudinaryService.deleteImage(old.substring(old.indexOf('|') + 1));
            }
            CloudinaryUploadResult r = cloudinaryService.uploadProductImage(image);
            product.setImageUrl(r.url() + "|" + r.publicId());
        } else if (dto.getImageUrl() != null && !dto.getImageUrl().isBlank()) {
            product.setImageUrl(dto.getImageUrl().trim());
        }

        return productMapper.toDto(productRepository.save(product));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm #" + id));
        String image = product.getImageUrl();
        if (image != null && image.contains("|")) {
            cloudinaryService.deleteImage(image.substring(image.indexOf('|') + 1));
        }
        productRepository.delete(product);
    }

    @Override
    @Transactional(readOnly = true)
    public long countProducts() {
        return productRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countByUser(Integer userId) {
        return productRepository.countByUserId(userId);
    }
}
