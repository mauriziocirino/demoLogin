<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="model.User" %>
<%
    List<User> users = (List<User>) request.getAttribute("users");
    User selectedUser = (User) request.getAttribute("selectedUser");
    String successMessage = (String) request.getAttribute("successMessage");
    String errorMessage = (String) request.getAttribute("errorMessage");
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Gestione Utenti</title>
    <style>
        body {
            font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
            background-color: #f7f9fa;
            color: #333;
            margin: 0;
            padding: 24px;
        }
        .container {
            max-width: 900px;
            margin: 0 auto;
            background: #ffffff;
            border-radius: 8px;
            padding: 28px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.08);
        }
        h1, h2 {
            color: #2c3e50;
            margin-top: 0;
        }
        .nav-links {
            margin-bottom: 20px;
        }
        .nav-links a {
            display: inline-block;
            margin-right: 12px;
            padding: 8px 14px;
            background-color: #e2e8f0;
            color: #334155;
            text-decoration: none;
            border-radius: 5px;
            font-size: 14px;
        }
        .nav-links a:hover {
            background-color: #cbd5e1;
        }
        .alert {
            padding: 12px 16px;
            border-radius: 6px;
            margin-bottom: 20px;
            font-size: 15px;
        }
        .alert-success {
            background-color: #d1fae5;
            color: #065f46;
            border: 1px solid #a7f3d0;
        }
        .alert-error {
            background-color: #fee2e2;
            color: #991b1b;
            border: 1px solid #fecaca;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin-bottom: 30px;
        }
        th, td {
            text-align: left;
            padding: 12px 14px;
            border-bottom: 1px solid #e2e8f0;
        }
        th {
            background-color: #f1f5f9;
            color: #475569;
            font-weight: 600;
        }
        tr:hover {
            background-color: #f8fafc;
        }
        .badge {
            display: inline-block;
            padding: 4px 8px;
            border-radius: 4px;
            font-size: 12px;
            font-weight: bold;
            text-transform: uppercase;
        }
        .badge-admin {
            background-color: #fed7aa;
            color: #9a3412;
        }
        .badge-user {
            background-color: #e0e7ff;
            color: #3730a3;
        }
        .form-card {
            background: #f8fafc;
            border: 1px solid #e2e8f0;
            border-radius: 8px;
            padding: 20px;
            margin-bottom: 24px;
        }
        .form-row {
            display: flex;
            gap: 16px;
            margin-bottom: 14px;
            flex-wrap: wrap;
        }
        .form-group {
            flex: 1;
            min-width: 180px;
        }
        label {
            display: block;
            margin-bottom: 6px;
            font-weight: 500;
            font-size: 14px;
        }
        input[type="text"], input[type="password"], input[type="email"], select {
            width: 100%;
            padding: 9px 12px;
            border: 1px solid #cbd5e1;
            border-radius: 5px;
            box-sizing: border-box;
            font-size: 14px;
        }
        .btn {
            display: inline-block;
            padding: 9px 18px;
            font-size: 14px;
            font-weight: 500;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            text-decoration: none;
            text-align: center;
        }
        .btn-primary {
            background-color: #2563eb;
            color: white;
        }
        .btn-primary:hover {
            background-color: #1d4ed8;
        }
        .btn-warning {
            background-color: #eab308;
            color: white;
            padding: 6px 12px;
            font-size: 13px;
        }
        .btn-danger {
            background-color: #ef4444;
            color: white;
            padding: 6px 12px;
            font-size: 13px;
        }
        .btn-secondary {
            background-color: #64748b;
            color: white;
        }
    </style>
</head>
<body>

<div class="container">
    <div class="nav-links">
        <a href="<%=request.getContextPath()%>/crud.jsp">&larr; Torna a Home CRUD</a>
        <a href="<%=request.getContextPath()%>/index.jsp">Home</a>
    </div>

    <h1>Gestione Utenti</h1>

    <% if (successMessage != null && !successMessage.isEmpty()) { %>
        <div class="alert alert-success"><%= successMessage %></div>
    <% } %>

    <% if (errorMessage != null && !errorMessage.isEmpty()) { %>
        <div class="alert alert-error"><%= errorMessage %></div>
    <% } %>

    <!-- Modulo Modifica Utente (se un utente è selezionato) -->
    <% if (selectedUser != null) { %>
    <div class="form-card" style="border-left: 4px solid #eab308;">
        <h2>Modifica Utente (ID: <%= selectedUser.getId() %>)</h2>
        <form method="POST" action="<%=request.getContextPath()%>/user">
            <input type="hidden" name="action" value="update">
            <input type="hidden" name="id" value="<%= selectedUser.getId() %>">

            <div class="form-row">
                <div class="form-group">
                    <label for="edit_user">Username</label>
                    <input type="text" id="edit_user" name="user" value="<%= selectedUser.getUser() %>" required>
                </div>
                <div class="form-group">
                    <label for="edit_pass">Nuova Password</label>
                    <input type="password" id="edit_pass" name="pass" value="<%= selectedUser.getPass() %>" required>
                </div>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="edit_email">Email</label>
                    <input type="email" id="edit_email" name="email" value="<%= selectedUser.getEmail() != null ? selectedUser.getEmail() : "" %>" required>
                </div>
                <div class="form-group">
                    <label for="edit_ruolo">Ruolo</label>
                    <select id="edit_ruolo" name="ruolo">
                        <option value="user" <%= "user".equalsIgnoreCase(selectedUser.getRuolo()) ? "selected" : "" %>>User</option>
                        <option value="admin" <%= "admin".equalsIgnoreCase(selectedUser.getRuolo()) ? "selected" : "" %>>Admin</option>
                    </select>
                </div>
            </div>

            <button type="submit" class="btn btn-primary">Salva Modifiche</button>
            <a href="<%=request.getContextPath()%>/user?action=list" class="btn btn-secondary">Annulla</a>
        </form>
    </div>
    <% } %>

    <!-- Modulo Creazione Nuovo Utente -->
    <div class="form-card" style="border-left: 4px solid #2563eb;">
        <h2>Crea Nuovo Utente</h2>
        <form method="POST" action="<%=request.getContextPath()%>/user">
            <input type="hidden" name="action" value="create">

            <div class="form-row">
                <div class="form-group">
                    <label for="create_user">Username *</label>
                    <input type="text" id="create_user" name="user" placeholder="es. mario.rossi" required>
                </div>
                <div class="form-group">
                    <label for="create_pass">Password *</label>
                    <input type="password" id="create_pass" name="pass" placeholder="••••••••" required>
                </div>
            </div>

            <div class="form-row">
                <div class="form-group">
                    <label for="create_email">Email *</label>
                    <input type="email" id="create_email" name="email" placeholder="mario.rossi@example.com" required>
                </div>
                <div class="form-group">
                    <label for="create_ruolo">Ruolo</label>
                    <select id="create_ruolo" name="ruolo">
                        <option value="user" selected>User</option>
                        <option value="admin">Admin</option>
                    </select>
                </div>
            </div>

            <button type="submit" class="btn btn-primary">Crea Utente</button>
            <button type="reset" class="btn btn-secondary">Reset</button>
        </form>
    </div>

    <!-- Tabella Elenco Utenti -->
    <h2>Elenco Utenti Registrati</h2>
    <% if (users != null && !users.isEmpty()) { %>
        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Username</th>
                    <th>Email</th>
                    <th>Ruolo</th>
                    <th style="text-align: right;">Azioni</th>
                </tr>
            </thead>
            <tbody>
            <% for (User u : users) { %>
                <tr>
                    <td><%= u.getId() %></td>
                    <td><strong><%= u.getUser() %></strong></td>
                    <td><%= u.getEmail() != null ? u.getEmail() : "-" %></td>
                    <td>
                        <span class="badge <%= "admin".equalsIgnoreCase(u.getRuolo()) ? "badge-admin" : "badge-user" %>">
                            <%= u.getRuolo() %>
                        </span>
                    </td>
                    <td style="text-align: right;">
                        <a href="<%=request.getContextPath()%>/user?action=view&id=<%= u.getId() %>" class="btn btn-warning">Modifica</a>
                        <a href="<%=request.getContextPath()%>/user?action=delete&id=<%= u.getId() %>"
                           class="btn btn-danger"
                           onclick="return confirm('Sei sicuro di voler eliminare l\'utente <%= u.getUser() %>?');">Elimina</a>
                    </td>
                </tr>
            <% } %>
            </tbody>
        </table>
    <% } else { %>
        <p>Nessun utente trovato nel database.</p>
    <% } %>

</div>

</body>
</html>
