<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String ctx = request.getContextPath();
    Integer userCount = (Integer) request.getAttribute("userCount");
    Integer postCount = (Integer) request.getAttribute("postCount");
    if (userCount == null) userCount = 0;
    if (postCount == null) postCount = 0;
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nickel – Admin</title>
    <link rel="stylesheet" href="<%= ctx %>/static/css/main.css">
    <link rel="stylesheet" href="<%= ctx %>/static/css/admin.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/components/header.jsp"/>

    <div class="admin-layout">
        <aside class="admin-sidebar">
            <h2>Admin</h2>
            <nav class="admin-nav">
                <a href="<%= ctx %>/admin/dashboard" class="active">Dashboard</a>
                <a href="<%= ctx %>/admin/users">Users</a>
                <a href="<%= ctx %>/admin/posts">Posts</a>
                <a href="<%= ctx %>/admin/chat">Chat</a>
            </nav>
        </aside>
        <main class="admin-content">
            <h1>Dashboard</h1>
            <div class="admin-stats">
                <div class="stat-card card">
                    <h3>Users</h3>
                    <p class="stat-value"><%= userCount %></p>
                </div>
                <div class="stat-card card">
                    <h3>Posts</h3>
                    <p class="stat-value"><%= postCount %></p>
                </div>
            </div>
        </main>
    </div>

    <jsp:include page="/WEB-INF/views/components/toast_component.jsp"/>
    <script>window.contextPath = '<%= ctx %>';</script>
</body>
</html>
