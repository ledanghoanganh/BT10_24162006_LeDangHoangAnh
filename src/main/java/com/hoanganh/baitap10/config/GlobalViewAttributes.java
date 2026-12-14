package com.hoanganh.baitap10.config;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.hoanganh.baitap10.entity.User;
import com.hoanganh.baitap10.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

/**
 * Cung cấp thuộc tính dùng chung cho mọi view Thymeleaf
 * và đồng bộ session.account khi đã xác thực qua Spring Security.
 */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalViewAttributes {

    private final UserRepository userRepository;

    @ModelAttribute("currentUri")
    public String currentUri(HttpServletRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            HttpSession session = request.getSession(true);
            if (session.getAttribute("account") == null) {
                User user = userRepository.findByUsernameOrEmailWithRole(auth.getName()).orElse(null);
                if (user != null) {
                    session.setAttribute("account", user);
                    session.setAttribute("username", user.getUsername());
                }
            }
        }
        return request.getRequestURI();
    }
}
