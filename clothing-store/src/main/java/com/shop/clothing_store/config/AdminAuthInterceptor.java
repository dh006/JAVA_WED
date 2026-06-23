package com.shop.clothing_store.config;

import com.shop.clothing_store.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        // Nếu chưa đăng nhập
        if (currentUser == null) {
            response.sendRedirect(request.getContextPath() + "/login?unauthorized");
            return false;
        }

        // Kiểm tra phân quyền: 1 (Super Admin), 2 (Staff), 3 (Editor)
        Integer role = currentUser.getRole();
        if (role == null || (role != 1 && role != 2 && role != 3)) {
            response.sendRedirect(request.getContextPath() + "/?unauthorized");
            return false;
        }

        return true;
    }
}
