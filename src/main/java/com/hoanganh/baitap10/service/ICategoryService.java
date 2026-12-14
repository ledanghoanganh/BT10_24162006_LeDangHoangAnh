package com.hoanganh.baitap10.service;

import java.util.List;

import com.hoanganh.baitap10.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface ICategoryService {
    void insert(Category category);
    void update(Category category);
    void delete(int cateid);
    Category findById(int cateid);
    List<Category> findAll();
    Page<Category> findAll(Pageable pageable);
    Page<Category> findByNameContaining(String keyword, Pageable pageable);
    List<Category> searchByName(String catname);
    Category findByCategoryname(String name);
    long count();
}
