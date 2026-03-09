package com.nickel.controller;

import com.nickel.entity.User;
import com.nickel.service.UserService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/users/*")
public class UserApiController extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User currentUser = (User) req.getSession().getAttribute("user");
        if (currentUser == null || !"ADMIN".equals(currentUser.getRole())) {
            writeJson(resp, HttpServletResponse.SC_FORBIDDEN, "{\"success\":false,\"message\":\"Forbidden\"}");
            return;
        }

        String pathInfo = req.getPathInfo();
        String userId = req.getParameter("userId");
        if (pathInfo == null || userId == null) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, "{\"success\":false,\"message\":\"Missing parameters\"}");
            return;
        }

        try {
            Long id = Long.parseLong(userId);
            switch (pathInfo) {
                case "/role":
                    String role = req.getParameter("role");
                    UserService.updateRole(id, role);
                    writeJson(resp, HttpServletResponse.SC_OK, "{\"success\":true,\"message\":\"Role updated\"}");
                    return;
                case "/deactivate":
                    UserService.deactivate(id);
                    writeJson(resp, HttpServletResponse.SC_OK, "{\"success\":true,\"message\":\"User deactivated\"}");
                    return;
                default:
                    writeJson(resp, HttpServletResponse.SC_NOT_FOUND, "{\"success\":false,\"message\":\"Unknown action\"}");
            }
        } catch (NumberFormatException e) {
            writeJson(resp, HttpServletResponse.SC_BAD_REQUEST, "{\"success\":false,\"message\":\"Invalid userId\"}");
        }
    }

    private void writeJson(HttpServletResponse resp, int status, String json) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().write(json);
    }
}
