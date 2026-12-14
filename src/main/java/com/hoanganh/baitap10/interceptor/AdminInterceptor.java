package com.hoanganh.baitap10.interceptor;

import com.hoanganh.baitap10.entity.User;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
        resp.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        resp.setHeader("Pragma", "no-cache");
        resp.setDateHeader("Expires", 0);

        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("account") : null;

        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        // Role 1 (Admin) và Role 2 (Manager) được truy cập /admin/**
        if (user.getRoleid() != 1 && user.getRoleid() != 2) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return false;
        }
        // Chỉ Admin (roleid == 1) mới được vào chức năng Quản lý User
        if (user.getRoleid() == 2 && req.getRequestURI().contains("/admin/users")) {
            resp.sendRedirect(req.getContextPath() + "/admin/categories");
            return false;
        }
        return true;
    }
}