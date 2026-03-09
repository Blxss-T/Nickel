<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.nickel.entity.User" %>
<%
    String ctx = request.getContextPath();
    User user = (User) session.getAttribute("user");
%>
<header class="site-header">
    <a href="<%= ctx %>/" class="logo">Nickel</a>
    <nav class="main-nav">
        <a href="<%= ctx %>/">Home</a>
        <% if (user != null) { %>
        <a href="<%= ctx %>/posts">Feed</a>
        <a href="<%= ctx %>/chat">Chat</a>
        <% if ("ADMIN".equals(user.getRole())) { %>
        <a href="<%= ctx %>/admin/dashboard">Admin</a>
        <% } %>
        <form method="post" action="<%= ctx %>/auth" class="inline-form">
            <input type="hidden" name="action" value="logout">
            <button type="submit" class="btn btn-small">Logout</button>
        </form>
        <% } else { %>
        <a href="<%= ctx %>/auth">Sign in</a>
        <% } %>
    </nav>
</header>
