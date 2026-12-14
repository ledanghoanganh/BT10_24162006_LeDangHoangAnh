package com.hoanganh.baitap10.controller;

import com.hoanganh.baitap10.dto.PendingProfileUpdate;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.security.CustomUserDetails;
import com.hoanganh.baitap10.service.CloudinaryService;
import com.hoanganh.baitap10.service.EmailService;
import com.hoanganh.baitap10.service.IUserService;
import com.hoanganh.baitap10.util.OtpUtil;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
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
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private static final String SESSION_PENDING_KEY = "PENDING_PROFILE_UPDATE";
    private static final long OTP_EXPIRE_MS = 5 * 60 * 1000L;

    private final IUserService userService;
    private final CloudinaryService cloudinaryService;
    private final EmailService emailService;

    @GetMapping
    public String profilePage(HttpSession session, Model model) {
        Object flash = session.getAttribute("flash_success");
        if (flash != null) {
            model.addAttribute("message", flash);
            session.removeAttribute("flash_success");
        }
        User currentUser = (User) session.getAttribute("account");
        User latestUser = userService.findById(currentUser.getId());
        if (latestUser != null) {
            session.setAttribute("account", latestUser);
            model.addAttribute("user", latestUser);
        } else {
            model.addAttribute("user", currentUser);
        }
        return "profile";
    }

    @PostMapping("/update")
    public String updateProfile(
            @RequestParam(value = "fullname", defaultValue = "") String fullname,
            @RequestParam(value = "phone", defaultValue = "") String phone,
            @RequestParam(value = "email", defaultValue = "") String email,
            @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
            HttpSession session,
            Model model) {
        User currentUser = (User) session.getAttribute("account");
        fullname = fullname.trim();
        phone = phone.trim();
        email = email.trim();

        if (fullname.isEmpty()) {
            model.addAttribute("error", "Họ và tên không được để trống!");
            model.addAttribute("user", currentUser);
            return "profile";
        }
        if (email.isEmpty() || !email.matches("^[\\w.-]+@([\\w-]+\\.)+[\\w-]{2,}$")) {
            model.addAttribute("error", "Địa chỉ email không đúng định dạng!");
            model.addAttribute("user", currentUser);
            return "profile";
        }
        if (!phone.isEmpty() && !phone.matches("^0[0-9]{9}$")) {
            model.addAttribute("error", "Số điện thoại phải có 10 chữ số và bắt đầu bằng số 0!");
            model.addAttribute("user", currentUser);
            return "profile";
        }

        String uploadedAvatarUrl = currentUser.getAvatar();
        try {
            if (avatarFile != null && !avatarFile.isEmpty()) {
                String newUrl = cloudinaryService.uploadAvatar(avatarFile);
                if (newUrl != null) {
                    uploadedAvatarUrl = newUrl;
                }
            }
        } catch (Exception e) {
            model.addAttribute("error", "Lỗi upload ảnh đại diện: " + e.getMessage());
            model.addAttribute("user", currentUser);
            return "profile";
        }

        if (email.equalsIgnoreCase(currentUser.getEmail())) {
            User updatedUser = userService.updateProfile(currentUser.getId(), fullname, phone, uploadedAvatarUrl);
            session.setAttribute("account", updatedUser);
            refreshAuthentication(updatedUser);
            model.addAttribute("message", "Cập nhật hồ sơ cá nhân thành công!");
            model.addAttribute("user", updatedUser);
            return "profile";
        }

        if (userService.checkExistEmailExceptUser(email, currentUser.getId())) {
            model.addAttribute("error", "Email '" + email + "' đã được sử dụng bởi một tài khoản khác!");
            model.addAttribute("user", currentUser);
            return "profile";
        }

        String otp = OtpUtil.generateOTP();
        PendingProfileUpdate pending = PendingProfileUpdate.builder()
                .userId(currentUser.getId())
                .newFullname(fullname)
                .newPhone(phone)
                .newEmail(email)
                .newAvatar(uploadedAvatarUrl)
                .otp(otp)
                .expireTime(System.currentTimeMillis() + OTP_EXPIRE_MS)
                .build();
        session.setAttribute(SESSION_PENDING_KEY, pending);

        String content = "<div style='font-family: Arial, sans-serif; border: 1px solid #e0e0e0; border-radius: 8px; padding: 20px;'>"
                + "<h2 style='color: #0d6efd; text-align: center;'>Xác thực thay đổi Email</h2>"
                + "<p>Xin chào <strong>" + fullname + "</strong>,</p>"
                + "<p>Mã OTP xác thực của bạn là: <strong style='font-size: 28px; color: #d63384; letter-spacing: 4px;'>"
                + otp + "</strong></p>"
                + "<p>Mã có hiệu lực trong vòng <strong>5 phút</strong>.</p></div>";
        emailService.sendEmail(email, "Mã xác thực thay đổi Email - VideoHub", content);

        return "redirect:/profile/verify-otp";
    }

    @GetMapping("/verify-otp")
    public String verifyOtpPage(HttpSession session, Model model) {
        PendingProfileUpdate pending = (PendingProfileUpdate) session.getAttribute(SESSION_PENDING_KEY);
        if (pending == null) {
            return "redirect:/profile";
        }
        model.addAttribute("newEmail", pending.getNewEmail());
        return "profile-verify-otp";
    }

    @PostMapping("/verify-otp")
    public String verifyOtpSubmit(
            @RequestParam(value = "action", required = false) String action,
            @RequestParam(value = "otp", required = false) String enteredOtp,
            HttpSession session,
            Model model) {
        PendingProfileUpdate pending = (PendingProfileUpdate) session.getAttribute(SESSION_PENDING_KEY);
        if (pending == null) {
            return "redirect:/profile";
        }

        if ("resend".equalsIgnoreCase(action)) {
            String newOtp = OtpUtil.generateOTP();
            pending.setOtp(newOtp);
            pending.setExpireTime(System.currentTimeMillis() + OTP_EXPIRE_MS);
            session.setAttribute(SESSION_PENDING_KEY, pending);

            emailService.sendEmail(pending.getNewEmail(), "Mã xác thực thay đổi Email (Gửi lại) - VideoHub",
                    "<p>Mã OTP mới của bạn là: <b style='font-size: 24px; color: #d63384;'>" + newOtp + "</b></p>");

            model.addAttribute("newEmail", pending.getNewEmail());
            model.addAttribute("message", "Đã gửi lại mã OTP thành công! Vui lòng kiểm tra hòm thư " + pending.getNewEmail());
            return "profile-verify-otp";
        }

        if (enteredOtp == null || enteredOtp.isBlank()) {
            model.addAttribute("newEmail", pending.getNewEmail());
            model.addAttribute("error", "Vui lòng nhập mã OTP!");
            return "profile-verify-otp";
        }
        if (System.currentTimeMillis() > pending.getExpireTime()) {
            model.addAttribute("newEmail", pending.getNewEmail());
            model.addAttribute("error", "Mã OTP đã hết hạn! Vui lòng bấm 'Gửi lại mã OTP'.");
            return "profile-verify-otp";
        }
        if (!pending.getOtp().equals(enteredOtp.trim())) {
            model.addAttribute("newEmail", pending.getNewEmail());
            model.addAttribute("error", "Mã OTP không chính xác. Vui lòng thử lại!");
            return "profile-verify-otp";
        }

        User updatedUser = userService.updateProfileWithEmail(
                pending.getUserId(),
                pending.getNewFullname(),
                pending.getNewPhone(),
                pending.getNewEmail(),
                pending.getNewAvatar());
        session.setAttribute("account", updatedUser);
        refreshAuthentication(updatedUser);
        session.removeAttribute(SESSION_PENDING_KEY);
        session.setAttribute("flash_success", "Cập nhật Email mới và thông tin hồ sơ thành công!");
        return "redirect:/profile";
    }

    private void refreshAuthentication(User updatedUser) {
        if (updatedUser == null) {
            return;
        }
        Authentication currentAuth = SecurityContextHolder.getContext().getAuthentication();
        if (currentAuth != null) {
            CustomUserDetails newPrincipal = CustomUserDetails.fromUser(updatedUser);
            UsernamePasswordAuthenticationToken newAuth = new UsernamePasswordAuthenticationToken(
                    newPrincipal, currentAuth.getCredentials(), newPrincipal.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(newAuth);
        }
    }
}
