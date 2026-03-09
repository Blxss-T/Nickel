package com.nickel.controller;

import com.nickel.entity.ChatHistory;
import com.nickel.entity.User;
import com.nickel.service.ChatHistoryService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/chat")
public class ChatController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth");
            return;
        }
        List<ChatHistory> history = ChatHistoryService.getRecent(100);
        req.setAttribute("chatHistory", history);
        req.setAttribute("user", user);
        req.getRequestDispatcher("/WEB-INF/views/chat.jsp").forward(req, resp);
    }
}
