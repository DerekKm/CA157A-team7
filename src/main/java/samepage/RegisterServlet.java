package samepage;

import java.io.IOException;
import java.util.Arrays;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UserDAO users = new UserDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (req.getSession(false) != null && req.getSession(false).getAttribute("user_id") instanceof Integer) {
            resp.sendRedirect(req.getContextPath() + "/index.jsp");
            return;
        }
        req.getRequestDispatcher("/register.jsp").forward(req, resp);
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String username = trim(req.getParameter("username"));
        String email = trim(req.getParameter("email"));
        String displayName = trim(req.getParameter("displayName"));
        String passwordText = req.getParameter("password");
        String confirm = req.getParameter("confirmPassword");
        if (username == null || email == null || displayName == null || passwordText == null ||
            !username.matches("[A-Za-z0-9_.-]{3,45}") || email.length() > 45 ||
            !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || displayName.isBlank() ||
            displayName.length() > 45 || passwordText.length() < 8 || passwordText.length() > 1024 ||
            !passwordText.equals(confirm)) {
            req.setAttribute("registerError", "Check your details. Passwords must match and be at least 8 characters.");
            req.getRequestDispatcher("/register.jsp").forward(req, resp);
            return;
        }
        char[] password = passwordText.toCharArray();
        try {
            String hash = PasswordUtil.hashPassword(password);
            if (!users.register(username, email, hash, displayName)) {
                req.setAttribute("registerError", "That username or email is already in use.");
                req.getRequestDispatcher("/register.jsp").forward(req, resp);
                return;
            }
            UserDAO.UserAccount account = users.findByUsername(username);
            HttpSession old = req.getSession(false);
            if (old != null) old.invalidate();
            HttpSession session = req.getSession(true);
            session.setAttribute("user_id", account.userId());
            session.setAttribute("username", account.username());
            session.setAttribute("role", account.role());
            session.setMaxInactiveInterval(30 * 60);
            resp.sendRedirect(req.getContextPath() + "/profile");
        } catch (Exception ex) {
            throw new ServletException("Unable to register account.", ex);
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    private String trim(String s) { return s == null ? null : s.trim(); }
}
