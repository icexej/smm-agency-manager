package com.smmagency.web;

import com.smmagency.auth.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Protects the two areas of the site:
 * /admin/** only for the administrator, /me/** only for employees.
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        SessionUser user = session == null ? null : (SessionUser) session.getAttribute(SessionUser.SESSION_KEY);
        String path = request.getRequestURI().substring(request.getContextPath().length());

        boolean allowed = path.startsWith("/admin")
                ? user != null && user.isAdmin()
                : user != null && !user.isAdmin();

        if (!allowed) {
            response.sendRedirect(request.getContextPath() + "/login");
        }
        return allowed;
    }
}
