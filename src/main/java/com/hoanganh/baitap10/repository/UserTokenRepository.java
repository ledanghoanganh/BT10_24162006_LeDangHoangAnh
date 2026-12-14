package com.hoanganh.baitap10.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hoanganh.baitap10.entity.UserToken;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {

    Optional<UserToken> findByJti(String jti);

    Optional<UserToken> findByTokenHash(String tokenHash);

    List<UserToken> findByUserIdOrderByIssuedAtDesc(Integer userId);

    List<UserToken> findByUserIdAndRevokedFalse(Integer userId);

    List<UserToken> findByFamilyIdAndRevokedFalse(String familyId);
}
