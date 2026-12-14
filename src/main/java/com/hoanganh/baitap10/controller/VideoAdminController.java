package com.hoanganh.baitap10.controller;

import java.util.Date;

import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.entity.Video;
import com.hoanganh.baitap10.service.FileStorageService;
import com.hoanganh.baitap10.service.ICategoryService;
import com.hoanganh.baitap10.service.IVideoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class VideoAdminController {

    private final IVideoService videoService;
    private final ICategoryService categoryService;
    private final FileStorageService fileStorageService;

    @GetMapping({"/videos", "/video/list"})
    public String listVideos(Model model) {
        model.addAttribute("listvideo", videoService.findAll());
        return "admin/video-list";
    }

    @GetMapping("/video/add")
    public String addForm(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "admin/video-add";
    }

    @PostMapping("/video/insert")
    public String insertVideo(
            @RequestParam(value = "videoId", defaultValue = "") String videoId,
            @RequestParam(value = "title", defaultValue = "") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "active", defaultValue = "1") int active,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "posterUrl", required = false) String posterUrl,
            @RequestParam(value = "videoPathUrl", required = false) String videoPathUrl,
            @RequestParam(value = "posterFile", required = false) MultipartFile posterFile,
            @RequestParam(value = "videoFile", required = false) MultipartFile videoFile,
            HttpSession session,
            Model model) {
        User currentUser = (User) session.getAttribute("account");
        String cleanId = videoId.trim();
        String cleanTitle = title.trim();

        Video video = Video.builder()
                .videoId(cleanId)
                .title(cleanTitle)
                .description(description)
                .active(active)
                .views(0)
                .createdDate(new Date())
                .user(currentUser)
                .build();

        if (cleanId.length() < 2 || cleanId.length() > 50) {
            model.addAttribute("error", "Mã Video từ 2 đến 50 ký tự");
            model.addAttribute("video", video);
            model.addAttribute("categories", categoryService.findAll());
            return "admin/video-add";
        }
        if (cleanTitle.length() < 2 || cleanTitle.length() > 500) {
            model.addAttribute("error", "Tiêu đề Video từ 2 đến 500 ký tự");
            model.addAttribute("video", video);
            model.addAttribute("categories", categoryService.findAll());
            return "admin/video-add";
        }

        if (categoryId != null) {
            video.setCategory(categoryService.findById(categoryId));
        }

        try {
            if (videoFile != null && !videoFile.isEmpty()) {
                video.setVideoPath(fileStorageService.storeFile(videoFile, "vid_", ".mp4"));
            } else {
                video.setVideoPath((videoPathUrl != null && !videoPathUrl.isBlank()) ? videoPathUrl.trim() : "sample.mp4");
            }

            if (posterFile != null && !posterFile.isEmpty()) {
                video.setPoster(fileStorageService.storeFile(posterFile, "poster_", ".png"));
            } else if (posterUrl != null && !posterUrl.isBlank()) {
                video.setPoster(posterUrl.trim());
            } else if (video.isYoutubeVideo()) {
                video.setPoster(video.getYoutubeThumbnailUrl());
            } else {
                video.setPoster("default-video.png");
            }
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi lưu file: " + e.getMessage());
            model.addAttribute("video", video);
            model.addAttribute("categories", categoryService.findAll());
            return "admin/video-add";
        }

        videoService.insert(video);
        return "redirect:/admin/videos";
    }

    @GetMapping("/video/edit")
    public String editForm(@RequestParam(value = "id", required = false) String id, Model model) {
        if (id != null && !id.isBlank()) {
            model.addAttribute("video", videoService.findById(id.trim()));
            model.addAttribute("categories", categoryService.findAll());
        }
        return "admin/video-edit";
    }

    @PostMapping("/video/update")
    public String updateVideo(
            @RequestParam("videoId") String videoId,
            @RequestParam(value = "title", defaultValue = "") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "active", defaultValue = "1") int active,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "posterUrl", required = false) String posterUrl,
            @RequestParam(value = "videoPathUrl", required = false) String videoPathUrl,
            @RequestParam(value = "posterFile", required = false) MultipartFile posterFile,
            @RequestParam(value = "videoFile", required = false) MultipartFile videoFile,
            Model model) {
        Video video = videoService.findById(videoId.trim());
        if (video != null) {
            String cleanTitle = title.trim();
            video.setTitle(cleanTitle);
            video.setDescription(description);
            video.setActive(active);

            if (cleanTitle.length() < 2 || cleanTitle.length() > 500) {
                model.addAttribute("error", "Tiêu đề Video từ 2 đến 500 ký tự");
                model.addAttribute("video", video);
                model.addAttribute("categories", categoryService.findAll());
                return "admin/video-edit";
            }

            video.setCategory(categoryId != null ? categoryService.findById(categoryId) : null);

            try {
                if (videoFile != null && !videoFile.isEmpty()) {
                    video.setVideoPath(fileStorageService.storeFile(videoFile, "vid_", ".mp4"));
                } else if (videoPathUrl != null && !videoPathUrl.isBlank()) {
                    video.setVideoPath(videoPathUrl.trim());
                }

                if (posterFile != null && !posterFile.isEmpty()) {
                    video.setPoster(fileStorageService.storeFile(posterFile, "poster_", ".png"));
                } else if (posterUrl != null && !posterUrl.isBlank()) {
                    video.setPoster(posterUrl.trim());
                } else if (video.isYoutubeVideo() && (video.getPoster() == null || video.getPoster().isBlank() || "default-video.png".equals(video.getPoster()))) {
                    video.setPoster(video.getYoutubeThumbnailUrl());
                }
            } catch (Exception e) {
                model.addAttribute("error", "Lỗi cập nhật file: " + e.getMessage());
                model.addAttribute("video", video);
                model.addAttribute("categories", categoryService.findAll());
                return "admin/video-edit";
            }

            videoService.update(video);
        }
        return "redirect:/admin/videos";
    }

    @GetMapping("/video/delete")
    public String deleteVideo(@RequestParam(value = "id", required = false) String id) {
        if (id != null && !id.isBlank()) {
            videoService.delete(id.trim());
        }
        return "redirect:/admin/videos";
    }
}
