<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String ctx = request.getContextPath();
    String captchaQuestion = (String) session.getAttribute("captchaQuestion");
    if (captchaQuestion == null) captchaQuestion = "? + ? = ?";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nickel – Sign in</title>
    <link rel="stylesheet" href="<%= ctx %>/static/css/main.css">
    <link rel="stylesheet" href="<%= ctx %>/static/css/auth.css">
</head>
<body class="auth-page">
    <div class="auth-beam auth-beam-1"></div>
    <div class="auth-beam auth-beam-2"></div>
    <div class="auth-beam auth-beam-3"></div>

    <main class="auth-container">
        <div class="auth-card glass">
            <h1 class="auth-logo">Nickel</h1>
            <p class="auth-tagline">Anonymous emotional support</p>

            <div class="auth-tabs">
                <button type="button" class="auth-tab active" data-tab="login">Sign in</button>
                <button type="button" class="auth-tab" data-tab="register">Sign up</button>
            </div>

            <form id="login-form" class="auth-form" method="post" action="<%= ctx %>/auth">
                <input type="hidden" name="action" value="login">
                <div class="form-group">
                    <label for="login-email">Email</label>
                    <input type="email" id="login-email" name="email" required placeholder="you@example.com">
                </div>
                <div class="form-group">
                    <label for="login-password">Password</label>
                    <input type="password" id="login-password" name="password" required>
                </div>
                <div class="captcha-box">
                    <label class="captcha-label"><%= captchaQuestion %></label>
                    <input type="text" name="captchaAnswer" required placeholder="Answer" class="captcha-input" autocomplete="off" inputmode="numeric" pattern="[0-9]*">
                </div>
                <button type="submit" class="btn btn-primary btn-block">Sign in</button>
            </form>

            <form id="register-form" class="auth-form hidden" method="post" action="<%= ctx %>/auth">
                <input type="hidden" name="action" value="register">
                <div class="form-group">
                    <label for="reg-name">Display name</label>
                    <input type="text" id="reg-name" name="name" required placeholder="Anonymous friend" maxlength="100">
                </div>
                <div class="form-group">
                    <label for="reg-email">Email</label>
                    <input type="email" id="reg-email" name="email" required placeholder="you@example.com">
                </div>
                <div class="form-group">
                    <label for="reg-password">Password</label>
                    <input type="password" id="reg-password" name="password" required minlength="6" placeholder="At least 6 characters">
                </div>
                <div class="form-group">
                    <label for="reg-confirm">Confirm password</label>
                    <input type="password" id="reg-confirm" name="confirmPassword" required minlength="6">
                </div>
                <button type="submit" class="btn btn-primary btn-block">Create account</button>
            </form>
        </div>
    </main>

    <jsp:include page="/WEB-INF/views/components/toast_component.jsp"/>
    <script>
        window.contextPath = '<%= ctx %>';
    </script>
    <script src="<%= ctx %>/static/js/auth.js"></script>
</body>
</html>
