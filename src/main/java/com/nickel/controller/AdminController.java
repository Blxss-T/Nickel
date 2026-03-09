package com.nickel.controller;

import com.nickel.entity.ChatHistory;
import com.nickel.entity.Post;
import com.nickel.entity.User;
import com.nickel.service.ChatCleanupService;
import com.nickel.service.ChatHistoryService;
import com.nickel.service.PostService;
import com.nickel.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/*")
public class AdminController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/auth");
            return;
        }

        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            pathInfo = "/dashboard";
        }

        switch (pathInfo) {
            case "/dashboard":
                req.setAttribute("userCount", UserService.listAll().size());
                req.setAttribute("postCount", PostService.listRecent(10000).size());
                req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
                break;
            case "/users":
                req.setAttribute("users", UserService.listAll());
                req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
                break;
            case "/posts":
                req.setAttribute("posts", PostService.listRecent(200));
                req.getRequestDispatcher("/WEB-INF/views/admin/posts.jsp").forward(req, resp);
                break;
            case "/chat":
                req.setAttribute("chatHistory", ChatHistoryService.getRecent(500));
                req.getRequestDispatcher("/WEB-INF/views/admin/chat.jsp").forward(req, resp);
                break;
            default:
                req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            resp.sendRedirect(req.getContextPath() + "/auth");
            return;
        }

        String pathInfo = req.getPathInfo();
        if ("/chat/cleanup".equals(pathInfo)) {
            String daysStr = req.getParameter("days");
            int days = 7;
            if (daysStr != null) {
                try {
                    days = Math.max(1, Math.min(365, Integer.parseInt(daysStr)));
                } catch (NumberFormatException ignored) { }
            }
            int deleted = ChatCleanupService.deleteOlderThan(days);
            req.getSession().setAttribute("toastType", "success");
            req.getSession().setAttribute("toastTitle", "Cleanup done");
            req.getSession().setAttribute("toastMessage", "Deleted " + deleted + " old chat messages.");
            resp.sendRedirect(req.getContextPath() + "/admin/chat");
            return;
        }
        if ("/chat/deleteAll".equals(pathInfo)) {
            ChatHistoryService.deleteAll();
            req.getSession().setAttribute("toastType", "success");
            req.getSession().setAttribute("toastTitle", "Cleared");
            req.getSession().setAttribute("toastMessage", "All chat history has been deleted.");
            resp.sendRedirect(req.getContextPath() + "/admin/chat");
            return;
        }
        if ("/posts/flag".equals(pathInfo)) {
            String idStr = req.getParameter("id");
            if (idStr != null) {
                try {
                    PostService.flagPost(Long.parseLong(idStr));
                } catch (NumberFormatException ignored) { }
            }
            resp.sendRedirect(req.getContextPath() + "/admin/posts");
            return;
        }
        if ("/posts/delete".equals(pathInfo)) {
            String idStr = req.getParameter("id");
            if (idStr != null) {
                try {
                    PostService.deletePost(Long.parseLong(idStr));
                } catch (NumberFormatException ignored) { }
            }
            resp.sendRedirect(req.getContextPath() + "/admin/posts");
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/admin");
    }
}
