<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.nickel.entity.ChatHistory" %>
<%@ page import="com.nickel.entity.User" %>
<%
    String ctx = request.getContextPath();
    List<ChatHistory> history = (List<ChatHistory>) request.getAttribute("chatHistory");
    User user = (User) request.getAttribute("user");
    if (history == null) history = List.of();
    String displayName = user != null ? user.getName() : "Anonymous";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nickel – Community chat</title>
    <link rel="stylesheet" href="<%= ctx %>/static/css/main.css">
    <link rel="stylesheet" href="<%= ctx %>/static/css/chat.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/components/header.jsp"/>

    <main class="chat-main">
        <header class="chat-header">
            <h1>Community chat</h1>
            <p>Real-time support. Be kind.</p>
        </header>

        <div class="chat-container">
            <div id="chat-messages" class="chat-messages">
                <% for (ChatHistory h : history) { %>
                <div class="chat-msg <%= "system".equals(h.getSenderUsername()) ? "chat-msg-system" : "" %>">
                    <span class="chat-sender"><%= h.getSenderUsername() %></span>
                    <span class="chat-content"><%= h.getMessage() %></span>
                </div>
                <% } %>
            </div>
            <form id="chat-form" class="chat-form">
                <input type="text" id="chat-input" placeholder="Type a message..." maxlength="2000" autocomplete="off">
                <button type="submit" class="btn btn-primary">Send</button>
            </form>
        </div>
    </main>

    <jsp:include page="/WEB-INF/views/components/footer.jsp"/>
    <script>window.contextPath = '<%= ctx %>'; window.chatUsername = '<%= displayName.replace("'", "\\'") %>';</script>
    <script src="<%= ctx %>/static/js/chat.js"></script>
</body>
</html>
