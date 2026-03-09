<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.nickel.entity.Post" %>
<%@ page import="com.nickel.entity.User" %>
<%
    String ctx = request.getContextPath();
    List<Post> recentPosts = (List<Post>) request.getAttribute("recentPosts");
    User user = (User) request.getAttribute("user");
    if (recentPosts == null) recentPosts = List.of();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nickel – Anonymous Emotional Support</title>
    <link rel="stylesheet" href="<%= ctx %>/static/css/main.css">
    <link rel="stylesheet" href="<%= ctx %>/static/css/animations.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/components/header.jsp"/>

    <section class="hero">
        <h1 class="hero-title">You are not alone.</h1>
        <p class="hero-subtitle">Share how you feel. Support others. Be part of a safe community.</p>
        <% if (user == null) { %>
        <a href="<%= ctx %>/auth" class="btn btn-primary btn-hero">Join Nickel</a>
        <% } else { %>
        <a href="<%= ctx %>/posts" class="btn btn-primary btn-hero">Go to feed</a>
        <% } %>
    </section>

    <section class="recent-posts">
        <h2 class="section-title">Recent support</h2>
        <% if (recentPosts.isEmpty()) { %>
        <p class="empty-state">No posts yet. Be the first to share.</p>
        <% } else { %>
        <ul class="post-list">
            <% for (Post p : recentPosts) { %>
            <li class="post-card card">
                <div class="post-mood"><%= p.getMood() != null ? p.getMood() : "" %></div>
                <h3 class="post-title"><%= p.getTitle() %></h3>
                <p class="post-content-preview"><%= p.getContent().length() > 150 ? p.getContent().substring(0, 150) + "..." : p.getContent() %></p>
                <span class="post-encouragement"><%= p.getEncouragementCount() %> encouragements</span>
            </li>
            <% } %>
        </ul>
        <% } %>
    </section>

    <jsp:include page="/WEB-INF/views/components/footer.jsp"/>
    <jsp:include page="/WEB-INF/views/components/toast_component.jsp"/>
    <script>window.contextPath = '<%= ctx %>';</script>
</body>
</html>
