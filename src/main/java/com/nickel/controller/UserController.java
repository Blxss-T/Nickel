package com.nickel.controller;

import com.nickel.entity.User;
import com.nickel.service.UserService;
import com.nickel.util.InputSanitizer;
import com.nickel.util.TwoFactorAuthUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@WebServlet("/auth")
public class UserController extends HttpServlet {

    private static final int CAPTCHA_MIN = 2;
    private static final int CAPTCHA_MAX = 9;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        ensureCaptcha(req);
        req.getRequestDispatcher("/WEB-INF/views/auth.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String action = req.getParameter("action");
        if ("logout".equals(action)) {
            req.getSession().invalidate();
            setToast(req.getSession(true), "success", "Logged out", "You have been logged out successfully.");
            resp.sendRedirect(req.getContextPath() + "/");
            return;
        }
        if ("login".equals(action)) {
            handleLogin(req, resp);
            return;
        }
        if ("register".equals(action)) {
            handleRegister(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/auth");
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        if (!isCaptchaValid(req)) {
            ensureCaptcha(req);
            setToast(req.getSession(), "error", "CAPTCHA failed", "Please solve the math challenge correctly.");
            req.getRequestDispatcher("/WEB-INF/views/auth.jsp").forward(req, resp);
            return;
        }
        clearCaptcha(req);

        String email = req.getParameter("email");
        String password = req.getParameter("password");
        Optional<String> cleanEmail = InputSanitizer.cleanEmail(email);
        if (cleanEmail.isEmpty() || password == null) {
            ensureCaptcha(req);
            setToast(req.getSession(), "error", "Invalid input", "Please provide valid email and password.");
            req.getRequestDispatcher("/WEB-INF/views/auth.jsp").forward(req, resp);
            return;
        }

        User user = UserService.authenticate(cleanEmail.get(), password);
        if (user == null) {
            ensureCaptcha(req);
            setToast(req.getSession(), "error", "Login failed", "Invalid email or password.");
            req.getRequestDispatcher("/WEB-INF/views/auth.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession(true);
        if ("ADMIN".equals(user.getRole()) && user.isTwoFactorEnabled() && user.getTwoFactorSecret() != null) {
            session.setAttribute("pendingAdmin2faUserId", user.getId());
            resp.sendRedirect(req.getContextPath() + "/admin-2fa");
            return;
        }

        session.setAttribute("user", user);
        setToast(session, "success", "Welcome back", "You have logged in successfully.");
        resp.sendRedirect(req.getContextPath() + "/posts");
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");

        if (password == null || !password.equals(confirmPassword) || password.length() < 6) {
            ensureCaptcha(req);
            setToast(req.getSession(), "error", "Registration failed", "Passwords must match and be at least 6 characters.");
            req.getRequestDispatcher("/WEB-INF/views/auth.jsp").forward(req, resp);
            return;
        }

        User user = UserService.register(name, email, password);
        if (user == null) {
            ensureCaptcha(req);
            setToast(req.getSession(), "error", "Registration failed", "Email may already be in use or input was invalid.");
            req.getRequestDispatcher("/WEB-INF/views/auth.jsp").forward(req, resp);
            return;
        }

        HttpSession session = req.getSession(true);
        session.setAttribute("user", user);
        setToast(session, "success", "Welcome", "Your account has been created successfully.");
        resp.sendRedirect(req.getContextPath() + "/posts");
    }

    public static void ensureCaptcha(HttpServletRequest req) {
        HttpSession session = req.getSession(true);
        int a = ThreadLocalRandom.current().nextInt(CAPTCHA_MIN, CAPTCHA_MAX + 1);
        int b = ThreadLocalRandom.current().nextInt(CAPTCHA_MIN, CAPTCHA_MAX + 1);
        session.setAttribute("captchaQuestion", a + " + " + b + " = ?");
        session.setAttribute("captchaAnswer", String.valueOf(a + b));
    }

    public static boolean isCaptchaValid(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) return false;
        String expected = (String) session.getAttribute("captchaAnswer");
        String submitted = req.getParameter("captchaAnswer");
        if (expected == null || submitted == null) return false;
        return expected.trim().equals(submitted.trim());
    }

    private void clearCaptcha(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.removeAttribute("captchaQuestion");
            session.removeAttribute("captchaAnswer");
        }
    }

    private void setToast(HttpSession session, String type, String title, String message) {
        session.setAttribute("toastType", type);
        session.setAttribute("toastTitle", title);
        session.setAttribute("toastMessage", message);
    }
}
