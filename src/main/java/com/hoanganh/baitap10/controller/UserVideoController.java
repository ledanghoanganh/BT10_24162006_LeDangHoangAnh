package com.hoanganh.baitap10.controller;

import java.util.Date;

import com.hoanganh.baitap10.entity.Category;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.entity.Video;
import com.hoanganh.baitap10.service.FileStorageService;
import com.hoanganh.baitap10.service.ICategoryService;
import com.hoanganh.baitap10.service.IUserService;
import com.hoanganh.baitap10.service.IVideoService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/video")
@RequiredArgsConstructor
public class UserVideoController {

    private static final int PAGE_SIZE = 6;
    private final IVideoService videoService;
    private final IUserService userService;
    private final ICategoryService categoryService;
    private final FileStorageService fileStorageService;

    @GetMapping
    public String listUserVideos(
            @RequestParam(value = "userId", required = false) Integer userId,
            @RequestParam(value = "page", defaultValue = "1") int page,
            HttpSession session,
            Model model) {
        User loggedInUser = (User) session.getAttribute("account");
        int targetUserId;

        if (userId != null) {
            targetUserId = userId;
        } else if (loggedInUser != null) {
            targetUserId = loggedInUser.getId();
        } else {
            return "redirect:/login";
        }

        page = Math.max(page, 1);
        User owner = userService.findById(targetUserId);
        if (owner == null) {
            owner = loggedInUser;
        }

        Page<Video> videoPage = videoService.findAllByUser(targetUserId, page, PAGE_SIZE);
        int totalPages = Math.max(videoPage.getTotalPages(), 1);

        model.addAttribute("videoList", videoPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", PAGE_SIZE);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalVideos", videoPage.getTotalElements());
        model.addAttribute("owner", owner);
        model.addAttribute("targetUserId", targetUserId);
        return "video-list";
    }

    @RequestMapping(value = "/detail", method = {RequestMethod.GET, RequestMethod.POST})
    public String videoDetail(@RequestParam(value = "id", required = false) String videoId, Model model) {
        if (videoId != null && !videoId.isBlank()) {
            String id = videoId.trim();
            videoService.increaseViews(id);
            Video video = videoService.findById(id);
            if (video != null) {
                model.addAttribute("video", video);
                return "video-detail";
            }
        }
        return "redirect:/home";
    }

    @GetMapping("/upload")
    public String uploadForm(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "video-upload";
    }

    @PostMapping("/upload")
    public String processUpload(
            @RequestParam(value = "videoId", required = false) String videoId,
            @RequestParam(value = "title", defaultValue = "") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "posterUrl", required = false) String posterUrl,
            @RequestParam(value = "videoPathUrl", required = false) String videoPathUrl,
            @RequestParam(value = "posterFile", required = false) MultipartFile posterFile,
            @RequestParam(value = "videoFile", required = false) MultipartFile videoFile,
            HttpSession session,
            Model model) {
        User loggedInUser = (User) session.getAttribute("account");
        String cleanTitle = title.trim();

        if (cleanTitle.length() < 2 || cleanTitle.length() > 500) {
            model.addAttribute("error", "Tiêu đề Video từ 2 đến 500 ký tự");
            model.addAttribute("categories", categoryService.findAll());
            return "video-upload";
        }

        String finalId = (videoId == null || videoId.isBlank())
                ? "VID" + (System.currentTimeMillis() % 1000000)
                : videoId.trim();

        Video video = Video.builder()
                .videoId(finalId)
                .title(cleanTitle)
                .description(description)
                .active(1)
                .views(0)
                .createdDate(new Date())
                .user(loggedInUser)
                .build();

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
                video.setPoster("https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=500");
            }
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi lưu file: " + e.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            return "video-upload";
        }

        videoService.insert(video);
        return "redirect:/video";
    }

    @GetMapping("/edit")
    public String editForm(@RequestParam("id") String videoId, HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("account");
        Video video = videoService.findById(videoId.trim());
        if (isOwnerOrAdmin(video, loggedInUser)) {
            model.addAttribute("video", video);
            model.addAttribute("categories", categoryService.findAll());
            return "video-edit";
        }
        return "redirect:/video";
    }

    @PostMapping("/update")
    public String processUpdate(
            @RequestParam("videoId") String videoId,
            @RequestParam(value = "title", defaultValue = "") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "posterUrl", required = false) String posterUrl,
            @RequestParam(value = "videoPathUrl", required = false) String videoPathUrl,
            @RequestParam(value = "posterFile", required = false) MultipartFile posterFile,
            @RequestParam(value = "videoFile", required = false) MultipartFile videoFile,
            HttpSession session,
            Model model) {
        User loggedInUser = (User) session.getAttribute("account");
        Video video = videoService.findById(videoId.trim());

        if (!isOwnerOrAdmin(video, loggedInUser)) {
            return "redirect:/video";
        }

        String cleanTitle = title.trim();
        if (cleanTitle.length() < 2 || cleanTitle.length() > 500) {
            video.setTitle(cleanTitle);
            model.addAttribute("error", "Tiêu đề Video từ 2 đến 500 ký tự");
            model.addAttribute("video", video);
            model.addAttribute("categories", categoryService.findAll());
            return "video-edit";
        }

        video.setTitle(cleanTitle);
        video.setDescription(description);
        Category cat = (categoryId != null) ? categoryService.findById(categoryId) : null;
        video.setCategory(cat);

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
            } else if (video.isYoutubeVideo() && (video.getPoster() == null || video.getPoster().isBlank())) {
                video.setPoster(video.getYoutubeThumbnailUrl());
            }
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi cập nhật file: " + e.getMessage());
            model.addAttribute("video", video);
            model.addAttribute("categories", categoryService.findAll());
            return "video-edit";
        }

        videoService.update(video);
        return "redirect:/video";
    }

    @GetMapping("/delete")
    public String deleteVideo(@RequestParam("id") String videoId, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("account");
        Video video = videoService.findById(videoId.trim());
        if (isOwnerOrAdmin(video, loggedInUser)) {
            videoService.delete(videoId.trim());
        }
        return "redirect:/video";
    }

    private boolean isOwnerOrAdmin(Video video, User user) {
        return video != null && user != null
                && ((video.getUser() != null && video.getUser().getId() == user.getId()) || user.getRoleid() == 1);
    }
}
