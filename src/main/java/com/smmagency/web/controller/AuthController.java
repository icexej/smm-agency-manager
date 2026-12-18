package com.smmagency.web.controller;

import com.smmagency.auth.SessionUser;
import com.smmagency.exception.AppException;
import com.smmagency.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/")
    public String home(HttpSession session) {
        SessionUser user = (SessionUser) session.getAttribute(SessionUser.SESSION_KEY);
        if (user == null) {
            return "redirect:/login";
        }
        return user.isAdmin() ? "redirect:/admin" : "redirect:/me";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        return session.getAttribute(SessionUser.SESSION_KEY) == null ? "login" : "redirect:/";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password,
                        HttpSession session, Model model) {
        try {
            session.setAttribute(SessionUser.SESSION_KEY, authService.login(email, password));
            return "redirect:/";
        } catch (AppException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("email", email);
            return "login";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
