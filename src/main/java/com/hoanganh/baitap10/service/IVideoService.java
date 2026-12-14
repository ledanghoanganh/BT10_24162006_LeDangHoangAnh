package com.hoanganh.baitap10.service;

import java.util.List;

import com.hoanganh.baitap10.entity.Video;
import org.springframework.data.domain.Page;

public interface IVideoService {
    void insert(Video video);
    void update(Video video);
    void delete(String videoId);
    Video findById(String videoId);
    List<Video> findAll();
    List<Video> findTop10Latest();
    Page<Video> findAllByUser(int userId, int page, int pageSize);
    void increaseViews(String videoId);
}
