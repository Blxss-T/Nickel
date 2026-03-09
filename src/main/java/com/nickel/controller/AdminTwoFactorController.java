package com.nickel.controller;

import com.nickel.entity.User;
import com.nickel.service.UserService;
import com.nickel.util.TwoFactorAuthUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/admin-2fa")
public class AdminTwoFactorController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Long pendingId = session != null ? (Long) session.getAttribute("pendingAdmin2faUserId") : null;
        if (pendingId == null) {
            resp.sendRedirect(req.getContextPath() + "/auth");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/admin2fa.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        HttpSession session = req.getSession(false);
        Long pendingId = session != null ? (Long) session.getAttribute("pendingAdmin2faUserId") : null;
        if (pendingId == null) {
            resp.sendRedirect(req.getContextPath() + "/auth");
            return;
        }

        String code = req.getParameter("code");
        User user = UserService.findById(pendingId);
        if (user == null || !TwoFactorAuthUtil.verifyCode(user.getTwoFactorSecret(), code)) {
            req.setAttribute("error", "Invalid or expired code. Please try again.");
            req.getRequestDispatcher("/WEB-INF/views/admin/admin2fa.jsp").forward(req, resp);
            return;
        }

        session.removeAttribute("pendingAdmin2faUserId");
        session.setAttribute("user", user);
        resp.sendRedirect(req.getContextPath() + "/admin");
    }
}
