package com.hoanganh.baitap10.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hoanganh.baitap10.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByNameIgnoreCase(String name);

    Optional<Role> findByName(String name);
}
