package com.hoanganh.baitap10.repository;

import java.util.Optional;

import com.hoanganh.baitap10.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.username = :keyword OR u.email = :keyword")
    Optional<User> findByUsernameOrEmail(@Param("keyword") String keyword);

    // Tìm kiếm phân trang cho Admin User CRUD (tìm theo username, fullname, email hoặc phone)
    @Query("SELECT u FROM User u WHERE "
            + "LOWER(u.username) LIKE LOWER(CONCAT('%', :kw, '%')) OR "
            + "LOWER(u.fullname) LIKE LOWER(CONCAT('%', :kw, '%')) OR "
            + "LOWER(u.email) LIKE LOWER(CONCAT('%', :kw, '%')) OR "
            + "LOWER(COALESCE(u.phone, '')) LIKE LOWER(CONCAT('%', :kw, '%'))")
    Page<User> searchPaginated(@Param("kw") String keyword, Pageable pageable);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmailAndIdNot(String email, int id);

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    Page<User> findByEmailContainingIgnoreCaseOrFullnameContainingIgnoreCase(
            String email, String fullname, Pageable pageable);

    @Query("""
            SELECT u
            FROM User u
            LEFT JOIN FETCH u.role
            WHERE LOWER(u.email) = LOWER(:email)
            """)
    Optional<User> findByEmailWithRole(@Param("email") String email);

    @Query("""
            SELECT u
            FROM User u
            LEFT JOIN FETCH u.role
            WHERE LOWER(u.username) = LOWER(:login) OR LOWER(u.email) = LOWER(:login)
            """)
    Optional<User> findByUsernameOrEmailWithRole(@Param("login") String login);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.user.id = :userId")
    long countProductsByUserId(@Param("userId") Integer userId);

    @Query("""
            SELECT u.id, COUNT(p.id)
            FROM User u LEFT JOIN u.products p
            GROUP BY u.id
            """)
    java.util.List<Object[]> countProductsForUsers();
}
