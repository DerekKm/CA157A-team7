package samepage;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/account/delete")
public class DeleteAccountServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute("user_id") instanceof Integer)) {
            resp.sendRedirect(req.getContextPath() + "/login"); return;
        }
        if (!"DELETE".equals(req.getParameter("confirmation"))) {
            resp.sendRedirect(req.getContextPath() + "/profile?deleteError=1"); return;
        }
        try {
            if (new UserDAO().deleteAccount((Integer)session.getAttribute("user_id"))) {
                session.invalidate();
                resp.sendRedirect(req.getContextPath() + "/index.jsp?accountDeleted=1");
            } else {
                resp.sendRedirect(req.getContextPath() + "/profile?deleteError=1");
            }
        } catch (Exception ex) { throw new ServletException("Unable to delete account.", ex); }
    }
}
