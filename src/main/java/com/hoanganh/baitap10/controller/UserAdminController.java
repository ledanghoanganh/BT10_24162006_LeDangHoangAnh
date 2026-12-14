package com.hoanganh.baitap10.controller;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import com.hoanganh.baitap10.dto.UserDTO;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.service.CloudinaryService;
import com.hoanganh.baitap10.service.IProductService;
import com.hoanganh.baitap10.service.IUserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class UserAdminController {

    private final IUserService userService;
    private final IProductService productService;
    private final CloudinaryService cloudinaryService;

    @RequestMapping({"", "/list", "/searchpaginated"})
    public String listAndSearch(
            ModelMap model,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page") Optional<Integer> page,
            @RequestParam(name = "size") Optional<Integer> size) {

        int currentPage = Math.max(page.orElse(1), 1);
        int pageSize = Math.max(size.orElse(5), 1);

        Pageable pageable = PageRequest.of(currentPage - 1, pageSize, Sort.by(Sort.Direction.DESC, "id"));
        Page<UserDTO> userPage = userService.searchUsersDto(keyword, pageable);
        if (StringUtils.hasText(keyword)) {
            model.addAttribute("keyword", keyword.trim());
        }

        int totalPages = userPage.getTotalPages();
        if (totalPages > 0) {
            int start = Math.max(1, currentPage - 2);
            int end = Math.min(currentPage + 2, totalPages);
            if (totalPages > 5) {
                if (end == totalPages) {
                    start = Math.max(1, end - 4);
                } else if (start == 1) {
                    end = Math.min(totalPages, start + 4);
                }
            }
            List<Integer> pageNumbers = IntStream.rangeClosed(start, end).boxed().toList();
            model.addAttribute("pageNumbers", pageNumbers);
        }

        model.addAttribute("userPage", userPage);
        model.addAttribute("totalProducts", productService.countProducts());
        return "admin/user-list";
    }

    @GetMapping("/add")
    public String addForm() {
        return "admin/user-add";
    }

    @PostMapping("/insert")
    public String insertUser(
            @RequestParam(value = "username", defaultValue = "") String username,
            @RequestParam(value = "password", defaultValue = "") String password,
            @RequestParam(value = "fullname", defaultValue = "") String fullname,
            @RequestParam(value = "email", defaultValue = "") String email,
            @RequestParam(value = "phone", defaultValue = "") String phone,
            @RequestParam(value = "roleid", defaultValue = "5") int roleid,
            @RequestParam(value = "status", defaultValue = "1") int status,
            @RequestParam(value = "avatarUrl", required = false) String avatarUrl,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            ModelMap model,
            RedirectAttributes redirectAttributes) {

        username = username.trim();
        fullname = fullname.trim();
        email = email.trim();
        phone = phone.trim();

        if (username.length() < 3 || username.length() > 50) {
            model.addAttribute("error", "Tên đăng nhập phải từ 3 đến 50 ký tự!");
            return "admin/user-add";
        }
        if (password.length() < 6) {
            model.addAttribute("error", "Mật khẩu phải từ 6 ký tự trở lên!");
            return "admin/user-add";
        }
        if (fullname.length() < 2) {
            model.addAttribute("error", "Họ và tên phải từ 2 ký tự trở lên!");
            return "admin/user-add";
        }
        if (!email.matches("^[\\w.-]+@([\\w-]+\\.)+[\\w-]{2,}$")) {
            model.addAttribute("error", "Email không đúng định dạng!");
            return "admin/user-add";
        }
        if (!phone.isEmpty() && !phone.matches("^0[0-9]{9}$")) {
            model.addAttribute("error", "Số điện thoại phải có 10 chữ số bắt đầu bằng 0!");
            return "admin/user-add";
        }
        if (userService.checkExistUsername(username)) {
            model.addAttribute("error", "Tên đăng nhập '" + username + "' đã tồn tại!");
            return "admin/user-add";
        }
        if (userService.checkExistEmail(email)) {
            model.addAttribute("error", "Email '" + email + "' đã tồn tại!");
            return "admin/user-add";
        }

        String finalAvatar = StringUtils.hasText(avatarUrl) ? avatarUrl.trim() : null;
        try {
            if (avatarFile != null && !avatarFile.isEmpty()) {
                finalAvatar = cloudinaryService.uploadAvatar(avatarFile);
            }
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi upload avatar: " + e.getMessage());
            return "admin/user-add";
        }

        userService.createByAdmin(username, password, email, fullname, phone, finalAvatar, roleid, status);
        redirectAttributes.addFlashAttribute("message", "Thêm người dùng '" + username + "' thành công!");
        return "redirect:/admin/users";
    }

    @GetMapping({"/edit", "/edit/{id}"})
    public String editForm(
            @PathVariable(value = "id", required = false) Integer pathId,
            @RequestParam(value = "id", required = false) Integer queryId,
            ModelMap model,
            RedirectAttributes redirectAttributes) {
        Integer targetId = (pathId != null) ? pathId : queryId;
        User u = (targetId != null) ? userService.findById(targetId) : null;
        if (u == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy người dùng cần sửa!");
            return "redirect:/admin/users";
        }
        model.addAttribute("u", u);
        return "admin/user-edit";
    }

    @PostMapping("/update")
    public String updateUser(
            @RequestParam("id") int id,
            @RequestParam(value = "fullname", defaultValue = "") String fullname,
            @RequestParam(value = "email", defaultValue = "") String email,
            @RequestParam(value = "phone", defaultValue = "") String phone,
            @RequestParam(value = "newPassword", required = false) String newPassword,
            @RequestParam(value = "roleid", defaultValue = "5") int roleid,
            @RequestParam(value = "status", defaultValue = "1") int status,
            @RequestParam(value = "avatarUrl", required = false) String avatarUrl,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            ModelMap model,
            RedirectAttributes redirectAttributes) {

        User existing = userService.findById(id);
        if (existing == null) {
            redirectAttributes.addFlashAttribute("error", "Tài khoản không tồn tại!");
            return "redirect:/admin/users";
        }

        fullname = fullname.trim();
        email = email.trim();
        phone = phone.trim();

        if (fullname.length() < 2) {
            model.addAttribute("error", "Họ và tên phải từ 2 ký tự trở lên!");
            model.addAttribute("u", existing);
            return "admin/user-edit";
        }
        if (!email.matches("^[\\w.-]+@([\\w-]+\\.)+[\\w-]{2,}$")) {
            model.addAttribute("error", "Email không đúng định dạng!");
            model.addAttribute("u", existing);
            return "admin/user-edit";
        }
        if (!phone.isEmpty() && !phone.matches("^0[0-9]{9}$")) {
            model.addAttribute("error", "Số điện thoại phải có 10 chữ số bắt đầu bằng 0!");
            model.addAttribute("u", existing);
            return "admin/user-edit";
        }
        if (userService.checkExistEmailExceptUser(email, id)) {
            model.addAttribute("error", "Email '" + email + "' đã được sử dụng bởi tài khoản khác!");
            model.addAttribute("u", existing);
            return "admin/user-edit";
        }
        if (StringUtils.hasText(newPassword) && newPassword.trim().length() < 6) {
            model.addAttribute("error", "Mật khẩu mới phải từ 6 ký tự trở lên (hoặc để trống nếu giữ nguyên)!");
            model.addAttribute("u", existing);
            return "admin/user-edit";
        }

        String finalAvatar = StringUtils.hasText(avatarUrl) ? avatarUrl.trim() : existing.getAvatar();
        try {
            if (avatarFile != null && !avatarFile.isEmpty()) {
                finalAvatar = cloudinaryService.uploadAvatar(avatarFile);
            }
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi upload avatar: " + e.getMessage());
            model.addAttribute("u", existing);
            return "admin/user-edit";
        }

        userService.updateByAdmin(id, fullname, email, phone,
                StringUtils.hasText(newPassword) ? newPassword.trim() : null,
                finalAvatar, roleid, status);
        redirectAttributes.addFlashAttribute("message", "Cập nhật người dùng #" + id + " thành công!");
        return "redirect:/admin/users";
    }

    @GetMapping({"/delete", "/delete/{id}"})
    public String deleteUser(
            @PathVariable(value = "id", required = false) Integer pathId,
            @RequestParam(value = "id", required = false) Integer queryId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Integer targetId = (pathId != null) ? pathId : queryId;
        User currentAdmin = (User) session.getAttribute("account");

        if (targetId == null) {
            return "redirect:/admin/users";
        }
        if (currentAdmin != null && currentAdmin.getId() == targetId) {
            redirectAttributes.addFlashAttribute("error", "Không thể tự xóa tài khoản Admin đang đăng nhập!");
            return "redirect:/admin/users";
        }

        try {
            userService.delete(targetId);
            redirectAttributes.addFlashAttribute("message", "Đã xóa người dùng #" + targetId);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Không thể xóa user (đang liên kết dữ liệu video): " + e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
