package com.hoanganh.baitap10.repository;

import java.util.List;
import java.util.Optional;

import com.hoanganh.baitap10.entity.Video;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VideoRepository extends JpaRepository<Video, String> {

    @Override
    @EntityGraph(attributePaths = { "user", "category" })
    List<Video> findAll();

    @Override
    @EntityGraph(attributePaths = { "user", "category" })
    Optional<Video> findById(String videoId);

    @EntityGraph(attributePaths = { "user" })
    List<Video> findTop10ByActiveOrderByCreatedDateDesc(int active);

    @EntityGraph(attributePaths = { "user" })
    Page<Video> findByUserIdOrderByCreatedDateDesc(int userId, Pageable pageable);

    @Modifying
    @Query("UPDATE Video v SET v.views = v.views + 1 WHERE v.videoId = :videoId")
    void increaseViews(@Param("videoId") String videoId);
}
