package com.hoanganh.baitap10.service.impl;

import java.util.List;

import com.hoanganh.baitap10.entity.Video;
import com.hoanganh.baitap10.repository.VideoRepository;
import com.hoanganh.baitap10.service.IVideoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class VideoServiceImpl implements IVideoService {

    private final VideoRepository videoRepo;

    @Override
    public void insert(Video video) {
        videoRepo.save(video);
    }

    @Override
    public void update(Video video) {
        videoRepo.save(video);
    }

    @Override
    public void delete(String videoId) {
        videoRepo.deleteById(videoId);
    }

    @Override
    @Transactional(readOnly = true)
    public Video findById(String videoId) {
        return videoRepo.findById(videoId).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Video> findAll() {
        return videoRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Video> findTop10Latest() {
        return videoRepo.findTop10ByActiveOrderByCreatedDateDesc(1);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Video> findAllByUser(int userId, int page, int pageSize) {
        return videoRepo.findByUserIdOrderByCreatedDateDesc(userId, PageRequest.of(Math.max(page - 1, 0), pageSize));
    }

    @Override
    public void increaseViews(String videoId) {
        videoRepo.increaseViews(videoId);
    }
}