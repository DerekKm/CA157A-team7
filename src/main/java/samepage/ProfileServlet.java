package samepage;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UserDAO users = new UserDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer userId = currentUser(req.getSession(false));
        if (userId == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        try {
            UserDAO.UserAccount account = users.findById(userId);
            if (account == null) { req.getSession(false).invalidate(); resp.sendRedirect(req.getContextPath() + "/login"); return; }
            req.setAttribute("account", account);
            req.getRequestDispatcher("/profile.jsp").forward(req, resp);
        } catch (Exception ex) { throw new ServletException("Unable to load profile.", ex); }
    }

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer userId = currentUser(req.getSession(false));
        if (userId == null) { resp.sendRedirect(req.getContextPath() + "/login"); return; }
        req.setCharacterEncoding("UTF-8");
        String displayName = trim(req.getParameter("displayName"));
        String email = trim(req.getParameter("email"));
        String bio = trim(req.getParameter("bio"));
        String picture = trim(req.getParameter("profilePictureUrl"));
        if (displayName == null || displayName.isBlank() || displayName.length() > 45 ||
            email == null || email.length() > 45 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") ||
            bio == null || bio.length() > 200 || picture != null && picture.length() > 80) {
            req.setAttribute("profileError", "Please check the profile fields and their length limits.");
            doGet(req, resp); return;
        }
        try {
            if (!users.updateProfile(userId, displayName, email, bio, picture == null || picture.isBlank() ? null : picture)) {
                req.setAttribute("profileError", "That email address is already in use.");
                doGet(req, resp); return;
            }
            req.setAttribute("profileSuccess", "Profile updated.");
            doGet(req, resp);
        } catch (Exception ex) { throw new ServletException("Unable to update profile.", ex); }
    }

    private Integer currentUser(HttpSession s) { return s != null && s.getAttribute("user_id") instanceof Integer ? (Integer)s.getAttribute("user_id") : null; }
    private String trim(String s) { return s == null ? null : s.trim(); }
}
