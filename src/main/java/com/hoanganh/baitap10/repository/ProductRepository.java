package com.hoanganh.baitap10.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hoanganh.baitap10.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query(
        value = """
            SELECT p FROM Product p JOIN FETCH p.user u
            WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """,
        countQuery = """
            SELECT COUNT(p) FROM Product p
            WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """
    )
    Page<Product> search(@Param("keyword") String keyword, Pageable pageable);

    @Query(
        value = """
            SELECT p FROM Product p
            JOIN FETCH p.user u
            LEFT JOIN FETCH p.category c
            WHERE (:categoryId IS NULL OR c.categoryid = :categoryId)
              AND (:keyword = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """,
        countQuery = """
            SELECT COUNT(p) FROM Product p
            LEFT JOIN p.category c
            WHERE (:categoryId IS NULL OR c.categoryid = :categoryId)
              AND (:keyword = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """
    )
    Page<Product> searchByCategoryAndKeyword(
            @Param("categoryId") Integer categoryId,
            @Param("keyword") String keyword,
            Pageable pageable);

    @Query("SELECT p FROM Product p JOIN FETCH p.user LEFT JOIN FETCH p.category WHERE p.id = :id")
    Optional<Product> findByIdWithUser(@Param("id") Long id);

    Page<Product> findByUserId(Integer userId, Pageable pageable);

    long countByUserId(Integer userId);

    long countByCategoryCategoryid(Integer categoryId);
}
