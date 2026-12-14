package com.hoanganh.baitap10.controller;

import com.hoanganh.baitap10.dto.RegisterRequest;
import com.hoanganh.baitap10.dto.ResetPasswordRequest;
import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.service.IOtpService;
import com.hoanganh.baitap10.service.IUserService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final IUserService userService;
    private final IOtpService otpService;

    @GetMapping("/login")
    public String loginPage(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/waiting";
        }
        return "login";
    }

    @GetMapping("/waiting")
    public String waiting(Authentication authentication, HttpSession session) {
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            boolean isAdminOrManager = authentication.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()) || "ROLE_MANAGER".equals(a.getAuthority()));
            return isAdminOrManager
                    ? "redirect:/admin/dashboard"
                    : "redirect:/home";
        }
        User user = (User) session.getAttribute("account");
        if (user == null) {
            return "redirect:/login";
        }
        return (user.getRoleid() == 1 || user.getRoleid() == 2)
                ? "redirect:/admin/dashboard"
                : "redirect:/home";
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(
            @Valid @ModelAttribute RegisterRequest req,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("alert", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "register";
        }
        if (!req.getPassword().equals(req.getRepassword())) {
            model.addAttribute("alert", "Mật khẩu xác nhận không khớp!");
            return "register";
        }

        String email = req.getEmail().trim();
        String username = req.getUsername().trim();
        String fullname = req.getFullname().trim();
        String phone = req.getPhone() != null ? req.getPhone().trim() : "";

        if (userService.checkExistEmail(email)) {
            model.addAttribute("alert", "Email đã tồn tại!");
            return "register";
        }
        if (userService.checkExistUsername(username)) {
            model.addAttribute("alert", "Tài khoản đã tồn tại!");
            return "register";
        }

        boolean success = userService.register(username, req.getPassword(), email, fullname, phone);
        if (!success) {
            model.addAttribute("alert", "Đăng ký thất bại! Vui lòng thử lại.");
            return "register";
        }

        otpService.sendRegisterOtp(email, fullname);
        session.setAttribute("REGISTER_USERNAME", username);
        session.setAttribute("REGISTER_EMAIL", email);

        return "redirect:/verify-otp";
    }

    @GetMapping("/verify-otp")
    public String verifyOtpPage(HttpSession session) {
        if (session.getAttribute("REGISTER_USERNAME") == null) {
            return "redirect:/register";
        }
        return "verify-otp";
    }

    @PostMapping("/verify-otp")
    public String processVerifyOtp(
            @RequestParam(value = "action", required = false) String action,
            @RequestParam(value = "otp", required = false) String enteredOtp,
            HttpSession session,
            Model model) {
        String username = (String) session.getAttribute("REGISTER_USERNAME");
        if (username == null) {
            return "redirect:/register";
        }

        String email = (String) session.getAttribute("REGISTER_EMAIL");
        if ("resend".equalsIgnoreCase(action)) {
            otpService.sendRegisterOtp(email, username);
            model.addAttribute("message", "Đã gửi lại mã OTP tới email của bạn!");
            return "verify-otp";
        }

        if (enteredOtp == null || enteredOtp.isBlank()) {
            model.addAttribute("error", "Vui lòng nhập mã OTP!");
            return "verify-otp";
        }

        if (otpService.verifyRegisterOtp(email, enteredOtp)) {
            userService.activateUser(username);
            session.removeAttribute("REGISTER_USERNAME");
            session.removeAttribute("REGISTER_EMAIL");
            return "redirect:/login?verified=true";
        }

        model.addAttribute("error", "Mã OTP không chính xác, đã hết hạn hoặc vượt quá số lần thử!");
        return "verify-otp";
    }

    @PostMapping("/resend-register-otp")
    public String resendRegisterOtp(HttpSession session, Model model) {
        String username = (String) session.getAttribute("REGISTER_USERNAME");
        String email = (String) session.getAttribute("REGISTER_EMAIL");
        if (username == null || email == null) {
            return "redirect:/register";
        }
        otpService.sendRegisterOtp(email, username);
        model.addAttribute("message", "Đã gửi lại mã OTP tới email của bạn!");
        return "verify-otp";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(
            @RequestParam(value = "keyword", required = false) String keyword,
            HttpSession session,
            Model model) {
        if (keyword == null || keyword.isBlank()) {
            model.addAttribute("error", "Vui lòng nhập Email hoặc Tài khoản!");
            return "forgot-password";
        }
        String kw = keyword.trim();
        if (kw.contains("@") && !kw.matches("^[\\w.-]+@([\\w-]+\\.)+[\\w-]{2,}$")) {
            model.addAttribute("error", "Email không đúng định dạng");
            return "forgot-password";
        }

        User user = userService.findByUsernameOrEmail(kw);
        if (user == null) {
            model.addAttribute("error", "Không tìm thấy tài khoản tương ứng!");
            return "forgot-password";
        }

        otpService.sendResetPasswordOtp(user.getEmail(), user.getFullname());
        session.setAttribute("RESET_USERNAME", user.getUsername());
        session.setAttribute("RESET_EMAIL", user.getEmail());

        return "redirect:/reset-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(HttpSession session) {
        if (session.getAttribute("RESET_USERNAME") == null) {
            return "redirect:/forgot-password";
        }
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(
            @Valid @ModelAttribute ResetPasswordRequest req,
            BindingResult bindingResult,
            HttpSession session,
            Model model) {
        String username = (String) session.getAttribute("RESET_USERNAME");
        if (username == null) {
            return "redirect:/forgot-password";
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", bindingResult.getAllErrors().get(0).getDefaultMessage());
            return "reset-password";
        }

        String email = (String) session.getAttribute("RESET_EMAIL");
        if (!otpService.verifyResetPasswordOtp(email, req.getOtp())) {
            model.addAttribute("error", "Mã OTP không chính xác, đã hết hạn hoặc vượt quá số lần thử!");
            return "reset-password";
        }
        if (!req.getNewPassword().equals(req.getConfirmPassword())) {
            model.addAttribute("error", "Mật khẩu xác nhận không khớp!");
            return "reset-password";
        }

        userService.updatePassword(username, req.getNewPassword());
        session.removeAttribute("RESET_USERNAME");
        session.removeAttribute("RESET_EMAIL");

        return "redirect:/login?reset=true";
    }
}
