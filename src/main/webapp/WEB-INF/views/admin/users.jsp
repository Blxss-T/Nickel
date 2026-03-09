<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.nickel.entity.User" %>
<%
    String ctx = request.getContextPath();
    List<User> users = (List<User>) request.getAttribute("users");
    if (users == null) users = List.of();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nickel – Users</title>
    <link rel="stylesheet" href="<%= ctx %>/static/css/main.css">
    <link rel="stylesheet" href="<%= ctx %>/static/css/admin.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/components/header.jsp"/>

    <div class="admin-layout">
        <aside class="admin-sidebar">
            <h2>Admin</h2>
            <nav class="admin-nav">
                <a href="<%= ctx %>/admin/dashboard">Dashboard</a>
                <a href="<%= ctx %>/admin/users" class="active">Users</a>
                <a href="<%= ctx %>/admin/posts">Posts</a>
                <a href="<%= ctx %>/admin/chat">Chat</a>
            </nav>
        </aside>
        <main class="admin-content">
            <h1>Users</h1>
            <table class="admin-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Active</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (User u : users) { %>
                    <tr>
                        <td><%= u.getId() %></td>
                        <td><%= u.getName() %></td>
                        <td><%= u.getEmail() %></td>
                        <td><%= u.getRole() %></td>
                        <td><%= u.isActive() ? "Yes" : "No" %></td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </main>
    </div>

    <jsp:include page="/WEB-INF/views/components/toast_component.jsp"/>
    <script>window.contextPath = '<%= ctx %>';</script>
</body>
</html>
