package samepage;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/media")
public class MediaServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private MediaDAO mediaDAO;
    @Override public void init() { mediaDAO = new MediaDAO(); }
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String query = request.getParameter("q");
        String type = request.getParameter("type");
        String genre = request.getParameter("genre");
        String creator = request.getParameter("creator");
        String series = request.getParameter("series");
        String year = request.getParameter("year");
        try {
            List<Media> mediaList = mediaDAO.searchMedia(
                    query, type, genre, creator, series, year);

            List<String> genres = mediaDAO.getAllGenres();
            request.setAttribute("mediaList", mediaList);
            request.setAttribute("genres", genres);
            request.setAttribute("searchText", query);
            request.setAttribute("selectedType", type);
            request.setAttribute("selectedGenre", genre);
            request.setAttribute("selectedCreator", creator);
            request.setAttribute("selectedSeries", series);
            request.setAttribute("selectedYear", year);
            RequestDispatcher dispatcher = request.getRequestDispatcher("/catalog.jsp");
            dispatcher.forward(request, response);
        } catch (Exception ex) {
            throw new ServletException("Unable to load media catalog.", ex);
        }
    }
}
