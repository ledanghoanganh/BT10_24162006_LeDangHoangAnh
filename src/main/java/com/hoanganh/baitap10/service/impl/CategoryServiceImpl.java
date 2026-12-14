package com.hoanganh.baitap10.service.impl;

import java.util.List;

import com.hoanganh.baitap10.entity.Category;
import com.hoanganh.baitap10.repository.CategoryRepository;
import com.hoanganh.baitap10.service.ICategoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class CategoryServiceImpl implements ICategoryService {

    private final CategoryRepository cateRepo;

    @Override
    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return cateRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Category> findAll(Pageable pageable) {
        return cateRepo.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Category> findByNameContaining(String keyword, Pageable pageable) {
        return cateRepo.findByCategorynameContainingIgnoreCase(keyword, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Category findById(int id) {
        return cateRepo.findById(id).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> searchByName(String keyword) {
        return cateRepo.findByCategorynameContainingIgnoreCase(keyword);
    }

    @Override
    public void insert(Category category) {
        if (cateRepo.findByCategoryname(category.getCategoryname()).isEmpty()) {
            cateRepo.save(category);
        }
    }

    @Override
    public void update(Category category) {
        if (cateRepo.existsById(category.getCategoryid())) {
            cateRepo.save(category);
        }
    }

    @Override
    public void delete(int id) {
        cateRepo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        return cateRepo.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Category findByCategoryname(String name) {
        return cateRepo.findByCategoryname(name).orElse(null);
    }
}
