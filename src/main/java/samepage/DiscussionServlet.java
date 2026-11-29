package samepage;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/discussions")
public class DiscussionServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final DiscussionDAO discussionDAO = new DiscussionDAO();
    private final GroupDAO groupDAO = new GroupDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Integer userId = userId(session);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        ensureCsrf(session);

        try {
            int groupId = positiveId(request.getParameter("groupId"));
            GroupDAO.GroupInfo group = groupDAO.getGroupForUser(userId, groupId);
            if (group == null) {
                response.sendRedirect(request.getContextPath() + "/groups");
                return;
            }

            String mediaText = request.getParameter("mediaId");
            Integer selectedMediaId = mediaText == null || mediaText.isBlank()
                    ? null : positiveId(mediaText);
            if (selectedMediaId != null &&
                    !discussionDAO.mediaBelongsToGroup(groupId, selectedMediaId)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "Media is not shared with this group.");
                return;
            }

            DiscussionThread selectedThread = null;
            List<DiscussionMessage> messages = null;

            String threadText = request.getParameter("threadId");

            if (threadText != null && !threadText.isBlank()) {

                selectedThread = discussionDAO.getThread(
                    positiveId(threadText), groupId
                );

                if (selectedThread == null) {
                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Discussion not found."
                    );
                    return;
                }

                if (selectedMediaId != null
                        && selectedMediaId != selectedThread.getMediaId()) {

                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Discussion does not belong to this media."
                    );
                    return;
                }

                selectedMediaId = selectedThread.getMediaId();

                if (!discussionDAO.mediaBelongsToGroup(
                        groupId, selectedMediaId)) {

                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Media is not shared with this group."
                    );
                    return;
                }
            }

            List<DiscussionThread> threads = selectedMediaId == null
                ? discussionDAO.getThreadsForGroup(groupId)
                : discussionDAO.getThreadsForGroup(groupId, selectedMediaId);

            Set<Integer> visibleThreads = new HashSet<>();

            for (DiscussionThread thread : threads) {

                if (canRevealThread(userId, thread)) {
                    visibleThreads.add(thread.getThreadId());
                }
            }

            Set<Integer> visibleMessages = new HashSet<>();

            // Only load messages when the entire thread is safe.
            if (selectedThread != null
                    && visibleThreads.contains(selectedThread.getThreadId())) {

                messages = discussionDAO.getMessages(
                    selectedThread.getThreadId()
                );

                for (DiscussionMessage message : messages) {

                    if (canReveal(
                            userId,
                            selectedThread.getMediaId(),
                            message.getSpoilerSeason(),
                            message.getSpoilerUnit())) {

                        visibleMessages.add(message.getMessageId());
                    }
                }
            }

            request.setAttribute("group", group);
            request.setAttribute("groupId", groupId);
            request.setAttribute("threads", threads);
            request.setAttribute("selectedThread", selectedThread);
            request.setAttribute("messages", messages);
            request.setAttribute("selectedMediaId", selectedMediaId);
            request.setAttribute("visibleThreadIds", visibleThreads);
            request.setAttribute("visibleMessageIds", visibleMessages);
            request.setAttribute("canCreateThreads",
                    groupDAO.canCreateThreads(userId, groupId));
            request.setAttribute("canModerate",
                    groupDAO.canModerate(userId, groupId));
            request.setAttribute("currentUserId", userId);
            request.setAttribute("csrf", session.getAttribute("groupCsrfToken"));
            request.getRequestDispatcher("/discussions.jsp").forward(request, response);
        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid discussion request.");
        } catch (Exception ex) {
            throw new ServletException("Unable to load discussions.", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        Integer userId = userId(session);
        if (userId == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (session.getAttribute("groupCsrfToken") == null ||
                !session.getAttribute("groupCsrfToken").equals(
                        request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Invalid form token.");
            return;
        }

        try {
            String action = request.getParameter("action");
            if ("createThread".equals(action)) {
                int groupId = positiveId(request.getParameter("groupId"));
                requireGroupMember(userId, groupId);
                if (!groupDAO.canCreateThreads(userId, groupId)) {
                    forbidden(response, "You cannot create discussions.");
                    return;
                }
                int mediaId = positiveId(request.getParameter("mediaId"));
                if (!discussionDAO.mediaBelongsToGroup(groupId, mediaId)) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                            "Media is not shared with this group.");
                    return;
                }
                boolean spoiler = "true".equals(request.getParameter("isSpoiler"));
                String title = required(request.getParameter("title"), 45);
                String topic = optional(request.getParameter("topic"), 45);
                Integer season = optionalSeason(request.getParameter("spoilerSeason"));
                String unit = optionalUnit(request.getParameter("spoilerUnit"));
                if (spoiler && season == null && unit == null) {
                    throw new IllegalArgumentException(
                            "A spoiler requires a season or episode/chapter threshold.");
                }
                discussionDAO.createThread(groupId, mediaId, userId, title, topic,
                        spoiler, season, unit);
                redirectGroup(request, response, groupId, mediaId);
                return;
            }

            if ("createMessage".equals(action)) {
                int threadId = positiveId(request.getParameter("threadId"));
                DiscussionThread thread = requireThread(threadId, userId);
                if (!canRevealThread(userId, thread)) {
                    redirectThread(request, response, thread);
                    return;
                }
                String content = required(request.getParameter("content"), 200);
                Integer season = optionalSeason(request.getParameter("spoilerSeason"));
                String unit = optionalUnit(request.getParameter("spoilerUnit"));
                discussionDAO.createMessage(threadId, userId, content, season, unit);
                redirectThread(request, response, thread);
                return;
            }

            if ("deleteThread".equals(action)) {
                int threadId = positiveId(request.getParameter("threadId"));
                DiscussionThread thread = requireThread(threadId, userId);
                boolean allowed = thread.getCreatorId() == userId ||
                        groupDAO.canModerate(userId, thread.getGroupId());
                if (!allowed) {
                    forbidden(response, "You cannot delete this discussion.");
                    return;
                }
                discussionDAO.deleteThread(threadId);
                redirectGroup(request, response, thread.getGroupId(), thread.getMediaId());
                return;
            }

            if ("deleteMessage".equals(action) || "hideMessage".equals(action)) {
                int messageId = positiveId(request.getParameter("messageId"));
                DiscussionMessage message = discussionDAO.getMessage(messageId);
                if (message == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "Message not found.");
                    return;
                }
                DiscussionThread thread = requireThread(message.getThreadId(), userId);
                boolean moderator = groupDAO.canModerate(userId, thread.getGroupId());
                if ("hideMessage".equals(action)) {
                    if (!moderator) {
                        forbidden(response, "Only moderators can hide messages.");
                        return;
                    }
                    discussionDAO.hideMessage(messageId, userId);
                } else {
                    if (message.getAuthorId() != userId && !moderator) {
                        forbidden(response, "You can only delete your own messages.");
                        return;
                    }
                    discussionDAO.deleteMessage(messageId);
                }
                redirectThread(request, response, thread);
                return;
            }
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unknown action.");
        } catch (AccessDeniedException ex) {
            response.sendRedirect(request.getContextPath() +
                    "/groups?status=groupUnavailable");
        } catch (IllegalArgumentException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
        } catch (Exception ex) {
            throw new ServletException("Unable to update discussion.", ex);
        }
    }

    private DiscussionThread requireThread(int threadId, int userId) throws Exception {
        DiscussionThread thread = discussionDAO.getThread(threadId);
        if (thread == null ||
                groupDAO.getGroupForUser(userId, thread.getGroupId()) == null) {
            throw new AccessDeniedException();
        }
        return thread;
    }

    private void requireGroupMember(int userId, int groupId) throws Exception {
        if (groupDAO.getGroupForUser(userId, groupId) == null) {
            throw new AccessDeniedException();
        }
    }

    private boolean canReveal(
            int userId, int mediaId,
            Integer season, String unit)
            throws Exception {

        boolean hasUnit = unit != null && !unit.isBlank();

        // No spoiler threshold.
        if (season == null && !hasUnit) {
            return true;
        }

        DiscussionDAO.Progress progress =
            discussionDAO.getProgress(userId, mediaId);

        // Completed media can be revealed.
        if ("completed".equalsIgnoreCase(progress.status())) {
            return true;
        }

        int requiredUnit = numericUnit(unit);

        // Episode or chapter only.
        if (season == null) {
            return progress.unit() >= requiredUnit;
        }

        // Season only.
        if (!hasUnit) {
            return progress.season() >= season;
        }

        // A later season has passed the spoiler threshold.
        if (progress.season() > season) {
            return true;
        }

        // Otherwise, compare episodes within the same season.
        return progress.season() == season
            && progress.unit() >= requiredUnit;
    }
    
    private boolean canRevealThread(
            int userId, DiscussionThread thread)
            throws Exception {

        // Protect older spoiler-marked threads
        // that have no defined threshold.
        if (thread.isSpoiler()
                && thread.getSpoilerSeason() == null
                && (thread.getSpoilerUnit() == null
                    || thread.getSpoilerUnit().isBlank())) {

            return false;
        }

        return canReveal(
            userId,
            thread.getMediaId(),
            thread.getSpoilerSeason(),
            thread.getSpoilerUnit()
        );
    }

    private static int numericUnit(String unit) {
        if (unit == null || unit.isBlank()) return 0;
        try { return Integer.parseInt(unit.trim()); }
        catch (NumberFormatException ex) { return Integer.MAX_VALUE; }
    }

    private static Integer optionalSeason(String value) {
        if (value == null || value.isBlank()) return null;
        int result = Integer.parseInt(value.trim());
        if (result < 0) throw new IllegalArgumentException("Season cannot be negative.");
        return result;
    }

    private static String required(String value, int max) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty() || result.length() > max) {
            throw new IllegalArgumentException("Input is required and must be " + max + " characters or fewer.");
        }
        return result;
    }

    private static String optional(String value, int max) {
        String result = value == null ? "" : value.trim();
        if (result.length() > max) {
            throw new IllegalArgumentException("Input must be " + max + " characters or fewer.");
        }
        return result;
    }

    private static String optionalUnit(String value) {
        String result = value == null ? "" : value.trim();
        if (result.isEmpty()) return null;
        if (result.length() > 45) {
            throw new IllegalArgumentException("Episode/chapter must be 45 characters or fewer.");
        }
        try {
            if (Integer.parseInt(result) < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Episode/chapter must be a nonnegative integer.");
        }
        return result;
    }

    private static Integer userId(HttpSession session) {
        return session != null && session.getAttribute("user_id") instanceof Integer
                ? (Integer) session.getAttribute("user_id") : null;
    }

    private static void ensureCsrf(HttpSession session) {
        if (session.getAttribute("groupCsrfToken") == null) {
            session.setAttribute("groupCsrfToken", UUID.randomUUID().toString());
        }
    }

    private static int positiveId(String value) {
        try {
            int id = Integer.parseInt(value);
            if (id > 0) return id;
        } catch (Exception ignored) {}
        throw new IllegalArgumentException("ID must be a positive number.");
    }

    private static void forbidden(HttpServletResponse response, String message)
            throws IOException {
        response.sendError(HttpServletResponse.SC_FORBIDDEN, message);
    }

    private static class AccessDeniedException extends Exception {
        private static final long serialVersionUID = 1L;
    }

    private void redirectGroup(HttpServletRequest request,
                               HttpServletResponse response,
                               int groupId, int mediaId) throws IOException {
        response.sendRedirect(request.getContextPath() +
                "/discussions?groupId=" + groupId + "&mediaId=" + mediaId);
    }

    private void redirectThread(
            HttpServletRequest request,
            HttpServletResponse response,
            DiscussionThread thread)
            throws IOException {

        response.sendRedirect(
            request.getContextPath() +
            "/discussions?groupId=" + thread.getGroupId() +
            "&mediaId=" + thread.getMediaId() +
            "&threadId=" + thread.getThreadId()
        );
    }
}
