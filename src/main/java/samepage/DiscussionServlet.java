package samepage;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/discussions")
public class DiscussionServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private DiscussionDAO dao = new DiscussionDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                !(session.getAttribute("user_id") instanceof Integer)) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );

            return;
        }

        try {
            int groupId = Integer.parseInt(
                request.getParameter("groupId")
            );

            String threadText =
                request.getParameter("threadId");

            List<DiscussionThread> threads =
                dao.getThreadsForGroup(groupId);

            request.setAttribute("threads", threads);
            request.setAttribute("groupId", groupId);

            if (threadText != null &&
                    !threadText.isBlank()) {

                int threadId =
                    Integer.parseInt(threadText);

                request.setAttribute(
                    "selectedThread",
                    dao.getThread(threadId)
                );

                request.setAttribute(
                    "messages",
                    dao.getMessages(threadId)
                );
            }

            request.getRequestDispatcher(
                "/discussions.jsp"
            ).forward(request, response);

        } catch (Exception e) {

            throw new ServletException(
                "Unable to load discussions.",
                e
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session =
            request.getSession(false);

        if (session == null ||
                !(session.getAttribute("user_id") instanceof Integer)) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );

            return;
        }

        int userId =
            (Integer) session.getAttribute("user_id");

        String action =
            request.getParameter("action");

        try {

            if ("createThread".equals(action)) {

                int groupId = Integer.parseInt(
                    request.getParameter("groupId")
                );

                int mediaId = Integer.parseInt(
                    request.getParameter("mediaId")
                );

                String title =
                    request.getParameter("title");

                String topic =
                    request.getParameter("topic");

                boolean spoiler =
                    "true".equals(
                        request.getParameter("isSpoiler")
                    );

                String seasonText =
                    request.getParameter("spoilerSeason");

                Integer season = null;

                if (seasonText != null &&
                        !seasonText.isBlank()) {

                    season =
                        Integer.parseInt(seasonText);
                }

                String spoilerUnit =
                    request.getParameter("spoilerUnit");

                dao.createThread(
                    groupId,
                    mediaId,
                    userId,
                    title,
                    topic,
                    spoiler,
                    season,
                    spoilerUnit
                );

                response.sendRedirect(
                    request.getContextPath() +
                    "/discussions?groupId=" +
                    groupId
                );

                return;
            }

            if ("createMessage".equals(action)) {

                int threadId = Integer.parseInt(
                    request.getParameter("threadId")
                );

                String content =
                    request.getParameter("content");

                String seasonText =
                    request.getParameter("spoilerSeason");

                Integer season = null;

                if (seasonText != null &&
                        !seasonText.isBlank()) {

                    season =
                        Integer.parseInt(seasonText);
                }

                String spoilerUnit =
                    request.getParameter("spoilerUnit");

                dao.createMessage(
                    threadId,
                    userId,
                    content,
                    season,
                    spoilerUnit
                );

                DiscussionThread thread =
                    dao.getThread(threadId);

                response.sendRedirect(
                    request.getContextPath() +
                    "/discussions?groupId=" +
                    thread.getGroupId() +
                    "&threadId=" +
                    threadId
                );

                return;
            }

            if ("deleteMessage".equals(action)) {

                int messageId = Integer.parseInt(
                    request.getParameter("messageId")
                );

                int threadId = Integer.parseInt(
                    request.getParameter("threadId")
                );

                dao.deleteMessage(messageId);

                DiscussionThread thread =
                    dao.getThread(threadId);

                response.sendRedirect(
                    request.getContextPath() +
                    "/discussions?groupId=" +
                    thread.getGroupId() +
                    "&threadId=" +
                    threadId
                );

                return;
            }

            if ("hideMessage".equals(action)) {

                int messageId = Integer.parseInt(
                    request.getParameter("messageId")
                );

                int threadId = Integer.parseInt(
                    request.getParameter("threadId")
                );

                dao.hideMessage(messageId);

                DiscussionThread thread =
                    dao.getThread(threadId);

                response.sendRedirect(
                    request.getContextPath() +
                    "/discussions?groupId=" +
                    thread.getGroupId() +
                    "&threadId=" +
                    threadId
                );

                return;
            }

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Unknown action."
            );

        } catch (Exception e) {

            throw new ServletException(
                "Unable to update discussion.",
                e
            );
        }
    }
}