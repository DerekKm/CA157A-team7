package samepage;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private void requireAdmin(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        HttpSession s = req.getSession(false);
        if (s == null || !(s.getAttribute("user_id") instanceof Integer)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Administrator access required.");
            return;
        }
        try {
            UserDAO.UserAccount current = new UserDAO().findById((Integer)s.getAttribute("user_id"));
            if (current == null || !"admin".equalsIgnoreCase(current.role())) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Administrator access required.");
                return;
            }
            s.setAttribute("role", current.role());
        } catch (Exception ex) {
            throw new ServletException("Unable to verify administrator permissions.", ex);
        }
    }
    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        requireAdmin(req, resp);
        if (resp.isCommitted() || resp.getStatus() == HttpServletResponse.SC_FORBIDDEN) return;
        try {
            req.setAttribute("users", new UserDAO().getAllUsers());
            MediaDAO mediaDAO = new MediaDAO();
            req.setAttribute("media", mediaDAO.searchMedia(null, null, null, null, null, null));
            req.setAttribute("genres", mediaDAO.getAllGenres());
            req.setAttribute("groups", new GroupDAO().getAllGroups());
            req.getRequestDispatcher("/admin.jsp").forward(req, resp);
        } catch (Exception ex) { throw new ServletException("Unable to load administrator dashboard.", ex); }
    }
    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        requireAdmin(req, resp);
        if (resp.isCommitted() || resp.getStatus() == HttpServletResponse.SC_FORBIDDEN) return;
        try {
            String action = req.getParameter("action");
            int id = req.getParameter("id") == null ? -1 : Integer.parseInt(req.getParameter("id"));
            if ("role".equals(action)) {
                String role = req.getParameter("role");
                if (!"admin".equals(role) && !"member".equals(role) && !"moderator".equals(role)) throw new IllegalArgumentException("Invalid role");
                new UserDAO().updateRole(id, role);
            } else if ("deleteUser".equals(action)) {
                HttpSession s = req.getSession(false);
                if ((Integer)s.getAttribute("user_id") == id) throw new IllegalArgumentException("Cannot delete the active administrator account.");
                new UserDAO().deleteAccount(id);
            } else if ("deleteMedia".equals(action)) {
                new MediaDAO().deleteMedia(id);
            } else if ("addMedia".equals(action) || "updateMedia".equals(action)) {
                String title = req.getParameter("title");
                String type = req.getParameter("type");
                String creator = req.getParameter("creator");
                String series = req.getParameter("series");
                String description = req.getParameter("description");
                String year = req.getParameter("year");
                String cover = req.getParameter("cover");
                String genre = req.getParameter("genre");
                if (genre != null && genre.isBlank()) genre = null;
                int seasons = Integer.parseInt(req.getParameter("seasons"));
                if (title == null || title.isBlank() || title.length() > 45 || type == null || type.length() > 45 ||
                    creator != null && creator.length() > 45 || series != null && series.length() > 45 ||
                    description != null && description.length() > 200 || year != null && year.length() > 20 ||
                    cover != null && cover.length() > 100 || genre != null && genre.length() > 45 ||
                    seasons < 0) throw new IllegalArgumentException("Invalid media fields");
                MediaDAO dao = new MediaDAO();
                if (genre != null && !dao.getAllGenres().contains(genre)) {
                    throw new IllegalArgumentException("Select a valid genre.");
                }
                if ("addMedia".equals(action)) {
                    dao.addMedia(title,type,creator,series,description,year,cover,seasons,genre);
                } else {
                    dao.updateMedia(id,title,type,creator,series,description,year,cover,seasons,genre);
                }
            } else if ("deleteGroup".equals(action)) {
                new GroupDAO().deleteGroup(id);
            } else {
                throw new IllegalArgumentException("Unknown action");
            }
            resp.sendRedirect(req.getContextPath() + "/admin?updated=1");
        } catch (Exception ex) { throw new ServletException("Unable to complete administrator action.", ex); }
    }
}
