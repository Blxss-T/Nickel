<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.nickel.entity.ChatHistory" %>
<%
    String ctx = request.getContextPath();
    List<ChatHistory> history = (List<ChatHistory>) request.getAttribute("chatHistory");
    if (history == null) history = List.of();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nickel – Chat history</title>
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
                <a href="<%= ctx %>/admin/users">Users</a>
                <a href="<%= ctx %>/admin/posts">Posts</a>
                <a href="<%= ctx %>/admin/chat" class="active">Chat</a>
            </nav>
        </aside>
        <main class="admin-content">
            <h1>Chat history</h1>
            <div class="admin-actions">
                <form method="post" action="<%= ctx %>/admin/chat/cleanup" class="inline-form">
                    <input type="number" name="days" value="7" min="1" max="365">
                    <button type="submit" class="btn btn-small">Delete older than (days)</button>
                </form>
                <form method="post" action="<%= ctx %>/admin/chat/deleteAll" class="inline-form">
                    <button type="submit" class="btn btn-small btn-danger">Delete all</button>
                </form>
            </div>
            <table class="admin-table">
                <thead>
                    <tr>
                        <th>Sender</th>
                        <th>Message</th>
                        <th>Time</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (ChatHistory h : history) { %>
                    <tr>
                        <td><%= h.getSenderUsername() %></td>
                        <td><%= h.getMessage().length() > 80 ? h.getMessage().substring(0, 80) + "..." : h.getMessage() %></td>
                        <td><%= h.getTimestamp() %></td>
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
