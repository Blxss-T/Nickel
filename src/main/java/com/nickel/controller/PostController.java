package com.nickel.controller;

import com.nickel.entity.Post;
import com.nickel.entity.User;
import com.nickel.service.PostService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/posts")
public class PostController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth");
            return;
        }

        List<Post> posts = PostService.listRecent(50);
        req.setAttribute("posts", posts);
        req.setAttribute("user", user);
        req.getRequestDispatcher("/WEB-INF/views/posts.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth");
            return;
        }

        String action = req.getParameter("action");
        if ("create".equals(action)) {
            String title = req.getParameter("title");
            String content = req.getParameter("content");
            String mood = req.getParameter("mood");
            Post post = PostService.createPost(user.getId(), title, content, mood);
            if (post != null) {
                req.getSession().setAttribute("toastType", "success");
                req.getSession().setAttribute("toastTitle", "Posted");
                req.getSession().setAttribute("toastMessage", "Your post has been shared.");
            } else {
                req.getSession().setAttribute("toastType", "error");
                req.getSession().setAttribute("toastTitle", "Failed");
                req.getSession().setAttribute("toastMessage", "Could not create post. Check your input.");
            }
            resp.sendRedirect(req.getContextPath() + "/posts");
            return;
        }
        if ("encourage".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null) {
                try {
                    PostService.encourage(Long.parseLong(idStr));
                } catch (NumberFormatException ignored) { }
            }
            resp.sendRedirect(req.getContextPath() + "/posts");
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/posts");
    }
}
