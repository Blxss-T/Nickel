<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.nickel.entity.Post" %>
<%
    String ctx = request.getContextPath();
    List<Post> posts = (List<Post>) request.getAttribute("posts");
    if (posts == null) posts = List.of();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nickel – Posts</title>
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
                <a href="<%= ctx %>/admin/posts" class="active">Posts</a>
                <a href="<%= ctx %>/admin/chat">Chat</a>
            </nav>
        </aside>
        <main class="admin-content">
            <h1>Posts</h1>
            <table class="admin-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Title</th>
                        <th>Mood</th>
                        <th>Encouragements</th>
                        <th>Flagged</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Post p : posts) { %>
                    <tr>
                        <td><%= p.getId() %></td>
                        <td><%= p.getTitle().length() > 40 ? p.getTitle().substring(0, 40) + "..." : p.getTitle() %></td>
                        <td><%= p.getMood() != null ? p.getMood() : "-" %></td>
                        <td><%= p.getEncouragementCount() %></td>
                        <td><%= p.isFlagged() ? "Yes" : "No" %></td>
                        <td>
                            <% if (!p.isFlagged()) { %>
                            <form method="post" action="<%= ctx %>/admin/posts/flag" class="inline-form">
                                <input type="hidden" name="id" value="<%= p.getId() %>">
                                <button type="submit" class="btn btn-small">Flag</button>
                            </form>
                            <% } %>
                            <form method="post" action="<%= ctx %>/admin/posts/delete" class="inline-form">
                                <input type="hidden" name="id" value="<%= p.getId() %>">
                                <button type="submit" class="btn btn-small btn-danger">Delete</button>
                            </form>
                        </td>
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
