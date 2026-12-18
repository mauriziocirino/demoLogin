package controller;

import jakarta.annotation.Resource;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.User;
import model.UserDAO;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.List;

@WebServlet(name = "userServlet", urlPatterns = {"/user", "/utente", "/userServlet"})
public class UserServlet extends HttpServlet {

    @Resource(name = "jdbc/crochetique")
    protected DataSource ds;

    protected UserDAO getUserDAO() {
        return (ds != null) ? new UserDAO(ds) : new UserDAO();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        processRequest(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        processRequest(req, resp);
    }

    private void processRequest(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null || action.trim().isEmpty()) {
            action = req.getParameter("query");
        }
        if (action == null || action.trim().isEmpty()) {
            action = "list";
        }

        UserDAO userDAO = getUserDAO();

        try {
            switch (action.toLowerCase()) {
                case "insert":
                case "create":
                case "add":
                    handleCreateUser(req, resp, userDAO);
                    break;

                case "update":
                case "modify":
                case "edit":
                    handleUpdateUser(req, resp, userDAO);
                    break;

                case "delete":
                case "remove":
                    handleDeleteUser(req, resp, userDAO);
                    break;

                case "view":
                case "get":
                case "detail":
                    handleViewUser(req, resp, userDAO);
                    break;

                case "select":
                case "list":
                default:
                    handleListUsers(req, resp, userDAO);
                    break;
            }
        } catch (Exception e) {
            req.setAttribute("errorMessage", "Errore durante l'operazione: " + e.getMessage());
            req.setAttribute("users", userDAO.doRetrieveAll());
            req.getRequestDispatcher("/gestioneUtenti.jsp").forward(req, resp);
        }
    }

    private void handleListUsers(HttpServletRequest req, HttpServletResponse resp, UserDAO userDAO)
            throws ServletException, IOException {
        List<User> users = userDAO.doRetrieveAll();
        req.setAttribute("users", users);
        req.getRequestDispatcher("/gestioneUtenti.jsp").forward(req, resp);
    }

    private void handleViewUser(HttpServletRequest req, HttpServletResponse resp, UserDAO userDAO)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr != null && !idStr.trim().isEmpty()) {
            int id = Integer.parseInt(idStr);
            User selectedUser = userDAO.doRetrieveById(id);
            req.setAttribute("selectedUser", selectedUser);
        }
        List<User> users = userDAO.doRetrieveAll();
        req.setAttribute("users", users);
        req.getRequestDispatcher("/gestioneUtenti.jsp").forward(req, resp);
    }

    private void handleCreateUser(HttpServletRequest req, HttpServletResponse resp, UserDAO userDAO)
            throws ServletException, IOException {
        String username = req.getParameter("username");
        if (username == null || username.trim().isEmpty()) {
            username = req.getParameter("user");
        }
        String pass = req.getParameter("pass");
        if (pass == null || pass.trim().isEmpty()) {
            pass = req.getParameter("password");
        }
        String email = req.getParameter("email");
        String ruolo = req.getParameter("ruolo");
        if (ruolo == null || ruolo.trim().isEmpty()) {
            ruolo = "user";
        }

        if (username == null || username.trim().isEmpty() || pass == null || pass.trim().isEmpty()) {
            req.setAttribute("errorMessage", "Username e password sono obbligatori.");
            req.setAttribute("users", userDAO.doRetrieveAll());
            req.getRequestDispatcher("/gestioneUtenti.jsp").forward(req, resp);
            return;
        }

        if (email == null || email.trim().isEmpty()) {
            email = username + "@crochetique.com";
        }

        // Verifica se l'username è già registrato
        if (userDAO.doRetrieveByUsername(username) != null) {
            req.setAttribute("errorMessage", "Username '" + username + "' già esistente.");
            req.setAttribute("users", userDAO.doRetrieveAll());
            req.getRequestDispatcher("/gestioneUtenti.jsp").forward(req, resp);
            return;
        }

        User newUser = new User(username, pass, email, ruolo);
        userDAO.doSave(newUser);

        req.setAttribute("successMessage", "Utente '" + username + "' creato con successo!");
        req.setAttribute("users", userDAO.doRetrieveAll());
        req.getRequestDispatcher("/gestioneUtenti.jsp").forward(req, resp);
    }

    private void handleUpdateUser(HttpServletRequest req, HttpServletResponse resp, UserDAO userDAO)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            req.setAttribute("errorMessage", "ID utente mancante per l'aggiornamento.");
            req.setAttribute("users", userDAO.doRetrieveAll());
            req.getRequestDispatcher("/gestioneUtenti.jsp").forward(req, resp);
            return;
        }

        int id = Integer.parseInt(idStr);
        String username = req.getParameter("username");
        if (username == null || username.trim().isEmpty()) {
            username = req.getParameter("user");
        }
        String pass = req.getParameter("pass");
        if (pass == null || pass.trim().isEmpty()) {
            pass = req.getParameter("password");
        }
        String email = req.getParameter("email");
        String ruolo = req.getParameter("ruolo");
        if (ruolo == null || ruolo.trim().isEmpty()) {
            ruolo = "user";
        }

        User existingUser = userDAO.doRetrieveById(id);
        if (existingUser == null) {
            req.setAttribute("errorMessage", "Utente con ID " + id + " non trovato.");
            req.setAttribute("users", userDAO.doRetrieveAll());
            req.getRequestDispatcher("/gestioneUtenti.jsp").forward(req, resp);
            return;
        }

        if (username != null && !username.trim().isEmpty()) {
            existingUser.setUser(username);
        }
        if (pass != null && !pass.trim().isEmpty()) {
            existingUser.setPass(pass);
        }
        if (email != null && !email.trim().isEmpty()) {
            existingUser.setEmail(email);
        }
        existingUser.setRuolo(ruolo);

        boolean updated = userDAO.doUpdate(existingUser);
        if (updated) {
            req.setAttribute("successMessage", "Utente ID " + id + " aggiornato con successo!");
        } else {
            req.setAttribute("errorMessage", "Impossibile aggiornare l'utente ID " + id);
        }

        req.setAttribute("users", userDAO.doRetrieveAll());
        req.getRequestDispatcher("/gestioneUtenti.jsp").forward(req, resp);
    }

    private void handleDeleteUser(HttpServletRequest req, HttpServletResponse resp, UserDAO userDAO)
            throws ServletException, IOException {
        String idStr = req.getParameter("id");
        if (idStr != null && !idStr.trim().isEmpty()) {
            int id = Integer.parseInt(idStr);
            boolean deleted = userDAO.doDelete(id);
            if (deleted) {
                req.setAttribute("successMessage", "Utente ID " + id + " eliminato con successo!");
            } else {
                req.setAttribute("errorMessage", "Impossibile eliminare l'utente ID " + id);
            }
        } else {
            req.setAttribute("errorMessage", "ID utente non specificato.");
        }

        req.setAttribute("users", userDAO.doRetrieveAll());
        req.getRequestDispatcher("/gestioneUtenti.jsp").forward(req, resp);
    }
}
