<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Nickel – Not found</title>
    <link rel="stylesheet" href="<%= ctx %>/static/css/main.css">
</head>
<body>
    <jsp:include page="/WEB-INF/views/components/header.jsp"/>
    <main class="error-main">
        <h1>404</h1>
        <p>This page doesn't exist.</p>
        <a href="<%= ctx %>/" class="btn btn-primary">Go home</a>
    </main>
</body>
</html>
