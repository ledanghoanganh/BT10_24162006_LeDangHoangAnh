package com.hoanganh.baitap10.controller;

import java.io.IOException;
import java.util.List;

import com.hoanganh.baitap10.service.FileStorageService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRange;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class MediaController {

    private static final long CHUNK_SIZE = 1024L * 1024L;
    private final FileStorageService fileStorageService;

    @GetMapping("/image")
    public ResponseEntity<Resource> serveImage(@RequestParam(value = "fname", required = false) String fname)
            throws IOException {
        Resource file = fileStorageService.loadAsResource(fname);
        if (file == null) {
            return ResponseEntity.notFound().build();
        }
        MediaType mediaType = MediaTypeFactory.getMediaType(file).orElse(MediaType.IMAGE_JPEG);
        return ResponseEntity.ok().contentType(mediaType).body(file);
    }

    @GetMapping("/video/stream")
    public ResponseEntity<ResourceRegion> streamVideo(
            @RequestParam(value = "fname", required = false) String fname,
            @RequestHeader HttpHeaders headers) throws IOException {
        Resource video = fileStorageService.loadAsResource(fname);
        if (video == null) {
            return ResponseEntity.notFound().build();
        }

        long contentLength = video.contentLength();
        List<HttpRange> ranges = headers.getRange();
        ResourceRegion region;
        if (ranges.isEmpty()) {
            region = new ResourceRegion(video, 0, Math.min(CHUNK_SIZE, contentLength));
        } else {
            HttpRange range = ranges.get(0);
            long start = range.getRangeStart(contentLength);
            long end = range.getRangeEnd(contentLength);
            region = new ResourceRegion(video, start, Math.min(CHUNK_SIZE, end - start + 1));
        }

        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                .contentType(MediaTypeFactory.getMediaType(video).orElse(MediaType.valueOf("video/mp4")))
                .body(region);
    }
}
