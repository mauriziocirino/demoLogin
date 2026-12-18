package controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.User;
import model.UserDAO;

import java.io.IOException;

@WebServlet(name = "loginServlet", urlPatterns = "/loginServlet")
public class loginServlet extends HttpServlet {

    /**
     * Per motivi di sicurezza, il login non deve mai essere elaborato via GET:
     * le credenziali non devono apparire nei parametri URL, nella cronologia o nei log del server.
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String user = request.getParameter("user");
            String pass = request.getParameter("pass");

            // Validazione input di base
            if (user == null || user.trim().isEmpty() || pass == null || pass.trim().isEmpty()) {
                request.setAttribute("errorMessage", "Inserisci sia lo username che la password.");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            user = user.trim();

            User usr = new User(user, pass);
            UserDAO udao = new UserDAO();

            if (udao.doCheckUser(usr) == 1) {
                // Difesa da Session Fixation: invalida la sessione precedente se esistente
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }

                // Crea una nuova sessione sicura
                session = request.getSession(true);
                session.setAttribute("user", usr.getUser());
                session.setMaxInactiveInterval(15 * 60); // 15 minuti di inattività

                // Salva anche l'oggetto User completo se presente
                User fullUser = udao.doRetrieveByUsername(user);
                if (fullUser != null) {
                    session.setAttribute("userSession", fullUser);
                    session.setAttribute("ruolo", fullUser.getRuolo());
                }

                session.setAttribute("successMessage", "Accesso effettuato con successo!");
                response.sendRedirect(request.getContextPath() + "/index.jsp");
            } else {
                // Imposta l'errore nel request scope per non inquinare la sessione
                request.setAttribute("errorMessage", "Credenziali non corrette. Riprova.");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
            }
        } catch (Exception e) {
            request.setAttribute("errorMessage", "Si è verificato un errore durante l'autenticazione: " + e.getMessage());
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}
