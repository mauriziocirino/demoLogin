<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%!
    // Metodo helper per sanificare l'output e prevenire attacchi Cross-Site Scripting (XSS)
    private String escapeHtml(String input) {
        if (input == null) return "";
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }
%>
<%
    // Recupera messaggi sia dal request scope che dal session scope
    String errorMessage = (String) request.getAttribute("errorMessage");
    if (errorMessage == null && session != null) {
        errorMessage = (String) session.getAttribute("errorMessage");
        session.removeAttribute("errorMessage"); // pattern flash message: rimuovi dopo la visualizzazione
    }

    String successMessage = (String) request.getAttribute("successMessage");
    if (successMessage == null && session != null) {
        successMessage = (String) session.getAttribute("successMessage");
        session.removeAttribute("successMessage");
    }

    // Verifica se l'utente è già loggato
    String currentUser = (session != null) ? (String) session.getAttribute("user") : null;
%>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Accedi | Crochetique</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/loginPage.css" type="text/css">
</head>
<body>

<div class="login-wrapper">
    <div class="login-card">
        <div class="login-header">
            <div class="login-logo">
                <!-- Icona lucchetto brand -->
                <svg xmlns="http://www.w3.org/2000/svg" width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                    <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                </svg>
            </div>
            <h1>Benvenuto</h1>
            <p>Inserisci le tue credenziali per accedere</p>
        </div>

        <% if (errorMessage != null && !errorMessage.trim().isEmpty()) { %>
            <div class="alert-box alert-danger" role="alert">
                <svg class="alert-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <circle cx="12" cy="12" r="10"></circle>
                    <line x1="12" y1="8" x2="12" y2="12"></line>
                    <line x1="12" y1="16" x2="12.01" y2="16"></line>
                </svg>
                <span><%= escapeHtml(errorMessage) %></span>
            </div>
        <% } %>

        <% if (successMessage != null && !successMessage.trim().isEmpty()) { %>
            <div class="alert-box alert-success" role="alert">
                <svg class="alert-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path>
                    <polyline points="22 4 12 14.01 9 11.01"></polyline>
                </svg>
                <span><%= escapeHtml(successMessage) %></span>
            </div>
        <% } %>

        <% if (currentUser != null) { %>
            <div class="alert-box alert-success">
                <span>Hai già effettuato l'accesso come <strong><%= escapeHtml(currentUser) %></strong>.</span>
            </div>
            <div style="text-align: center; margin-top: 15px;">
                <a href="<%= request.getContextPath() %>/index.jsp" class="btn-submit" style="display: block; text-decoration: none; text-align: center;">Vai alla Dashboard</a>
            </div>
        <% } else { %>
            <!-- Form di login sicuro: metodo POST, autocomplete specifici, protezioni HTML5 -->
            <form method="POST" action="<%= request.getContextPath() %>/loginServlet" autocomplete="on">
                <div class="form-group">
                    <label for="user">Username o Email</label>
                    <div class="input-container">
                        <svg class="input-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                            <circle cx="12" cy="7" r="4"></circle>
                        </svg>
                        <input type="text"
                               id="user"
                               name="user"
                               class="form-control"
                               placeholder="es. mariorossi"
                               autocomplete="username"
                               autocapitalize="none"
                               autocorrect="off"
                               spellcheck="false"
                               maxlength="50"
                               required
                               autofocus>
                    </div>
                </div>

                <div class="form-group">
                    <label for="pass">Password</label>
                    <div class="input-container">
                        <svg class="input-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <rect x="3" y="11" width="18" height="11" rx="2" ry="2"></rect>
                            <path d="M7 11V7a5 5 0 0 1 10 0v4"></path>
                        </svg>
                        <input type="password"
                               id="pass"
                               name="pass"
                               class="form-control"
                               placeholder="••••••••"
                               autocomplete="current-password"
                               maxlength="100"
                               required>
                        <button type="button" class="toggle-password" id="togglePassword" aria-label="Mostra o nascondi password" title="Mostra/Nascondi password">
                            <svg id="eyeIcon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                                <circle cx="12" cy="12" r="3"></circle>
                            </svg>
                        </button>
                    </div>
                </div>

                <button type="submit" class="btn-submit">Accedi</button>
            </form>
        <% } %>

        <div class="login-footer">
            <a href="<%= request.getContextPath() %>/index.jsp">&larr; Torna alla Home</a>
        </div>
    </div>
</div>

<script>
    // Toggle visibilità password
    const toggleBtn = document.getElementById('togglePassword');
    const passInput = document.getElementById('pass');
    const eyeIcon = document.getElementById('eyeIcon');

    if (toggleBtn && passInput) {
        toggleBtn.addEventListener('click', function () {
            const isPassword = passInput.getAttribute('type') === 'password';
            passInput.setAttribute('type', isPassword ? 'text' : 'password');

            // Cambia l'icona
            if (isPassword) {
                eyeIcon.innerHTML = `
                    <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"></path>
                    <line x1="1" y1="1" x2="23" y2="23"></line>
                `;
            } else {
                eyeIcon.innerHTML = `
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                    <circle cx="12" cy="12" r="3"></circle>
                `;
            }
        });
    }
</script>

</body>
</html>
