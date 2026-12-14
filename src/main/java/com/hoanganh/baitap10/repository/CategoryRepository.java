package com.hoanganh.baitap10.repository;

import java.util.List;
import java.util.Optional;

import com.hoanganh.baitap10.entity.Category;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Integer> {

    List<Category> findByCategorynameContainingIgnoreCase(String keyword);

    // Tìm kiếm & phân trang tương ứng mẫu findByNameContaining của giảng viên
    Page<Category> findByCategorynameContainingIgnoreCase(String keyword, Pageable pageable);

    Optional<Category> findByCategoryname(String categoryname);
}
