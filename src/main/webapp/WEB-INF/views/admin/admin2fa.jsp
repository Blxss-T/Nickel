<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nickel – Verify 2FA</title>
    <link rel="stylesheet" href="<%= ctx %>/static/css/main.css">
    <link rel="stylesheet" href="<%= ctx %>/static/css/auth.css">
</head>
<body class="auth-page">
    <main class="auth-container">
        <div class="auth-card glass">
            <h1 class="auth-logo">Nickel</h1>
            <p class="auth-tagline">Two-factor verification</p>
            <p class="auth-tagline">Enter the 6-digit code from your authenticator app</p>

            <% if (error != null) { %>
            <div class="alert alert-error"><%= error %></div>
            <% } %>

            <form method="post" action="<%= ctx %>/admin-2fa" class="auth-form">
                <div class="form-group">
                    <label for="code">Verification code</label>
                    <input type="text" id="code" name="code" required placeholder="000000" maxlength="6" pattern="[0-9]{6}" autocomplete="one-time-code" inputmode="numeric" autofocus>
                </div>
                <button type="submit" class="btn btn-primary btn-block">Verify</button>
            </form>
        </div>
    </main>
</body>
</html>
