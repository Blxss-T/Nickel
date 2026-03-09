<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.nickel.entity.Post" %>
<%@ page import="com.nickel.entity.User" %>
<%
    String ctx = request.getContextPath();
    List<Post> posts = (List<Post>) request.getAttribute("posts");
    User user = (User) request.getAttribute("user");
    if (posts == null) posts = List.of();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nickel – Feed</title>
    <link rel="stylesheet" href="<%= ctx %>/static/css/main.css">
    <link rel="stylesheet" href="<%= ctx %>/static/css/animations.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/components/header.jsp"/>

    <main class="feed-main">
        <header class="feed-header">
            <h1>Community feed</h1>
            <p>Share anonymously. Support others.</p>
        </header>

        <div class="create-post card">
            <h2>Share how you feel</h2>
            <form method="post" action="<%= ctx %>/posts" class="post-form">
                <input type="hidden" name="action" value="create">
                <div class="form-group">
                    <label for="title">Title</label>
                    <input type="text" id="title" name="title" required placeholder="A short title" maxlength="200">
                </div>
                <div class="form-group">
                    <label for="mood">Mood (optional)</label>
                    <input type="text" id="mood" name="mood" placeholder="e.g. hopeful, tired, grateful" maxlength="50">
                </div>
                <div class="form-group">
                    <label for="content">Content</label>
                    <textarea id="content" name="content" required placeholder="Share what's on your mind..." rows="5"></textarea>
                </div>
                <button type="submit" class="btn btn-primary">Post</button>
            </form>
        </div>

        <ul class="post-list">
            <% for (Post p : posts) { %>
            <li class="post-card card">
                <div class="post-mood"><%= p.getMood() != null && !p.getMood().isEmpty() ? p.getMood() : "" %></div>
                <h3 class="post-title"><%= p.getTitle() %></h3>
                <p class="post-content"><%= p.getContent() %></p>
                <div class="post-meta">
                    <span class="post-encouragement"><%= p.getEncouragementCount() %> encouragements</span>
                    <form method="post" action="<%= ctx %>/posts" class="inline-form">
                        <input type="hidden" name="action" value="encourage">
                        <input type="hidden" name="id" value="<%= p.getId() %>">
                        <button type="submit" class="btn btn-small">Encourage</button>
                    </form>
                </div>
            </li>
            <% } %>
        </ul>
    </main>

    <jsp:include page="/WEB-INF/views/components/footer.jsp"/>
    <jsp:include page="/WEB-INF/views/components/toast_component.jsp"/>
    <script>window.contextPath = '<%= ctx %>';</script>
</body>
</html>
