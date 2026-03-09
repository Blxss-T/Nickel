<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String toastType = (String) session.getAttribute("toastType");
    String toastTitle = (String) session.getAttribute("toastTitle");
    String toastMessage = (String) session.getAttribute("toastMessage");
    if (toastType != null && (toastTitle != null || toastMessage != null)) {
        session.removeAttribute("toastType");
        session.removeAttribute("toastTitle");
        session.removeAttribute("toastMessage");
%>
<div id="toast" class="toast toast-<%= toastType %>" role="alert">
    <% if (toastTitle != null && !toastTitle.isEmpty()) { %>
    <strong class="toast-title"><%= toastTitle %></strong>
    <% } %>
    <% if (toastMessage != null && !toastMessage.isEmpty()) { %>
    <span class="toast-message"><%= toastMessage %></span>
    <% } %>
</div>
<script>
    (function() {
        var t = document.getElementById('toast');
        if (t) {
            t.classList.add('toast-visible');
            setTimeout(function() {
                t.classList.remove('toast-visible');
                setTimeout(function() { t.remove(); }, 300);
            }, 4000);
        }
    })();
</script>
<%
    }
%>
