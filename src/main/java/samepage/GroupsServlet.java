package samepage;

import java.io.IOException;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/groups")
public class GroupsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final GroupDAO dao = new GroupDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
                !(session.getAttribute("user_id")
                    instanceof Integer)) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );
            return;
        }

        int userId = (Integer) session.getAttribute("user_id");

        // Create a form token for this session.
        if (session.getAttribute("groupCsrfToken") == null) {
            session.setAttribute(
                "groupCsrfToken",
                UUID.randomUUID().toString()
            );
        }

        String idText = request.getParameter("groupId");

        try {
            // No group ID: show the user's groups.
            if (idText == null || idText.isBlank()) {

                request.setAttribute(
                    "groups",
                    dao.getGroupsForUser(userId)
                );

                request.getRequestDispatcher("/groups.jsp")
                       .forward(request, response);
                return;
            }

            // Group ID provided: show its shared media.
            int groupId = positiveId(idText);

            GroupDAO.GroupInfo group =
                dao.getGroupForUser(userId, groupId);

            if (group == null) {
                response.sendRedirect(
                    request.getContextPath() +
                    "/groups?status=groupUnavailable"
                );
                return;
            }

            boolean canEdit =
                dao.canEditGroupMedia(userId, groupId);

            request.setAttribute("group", group);
            request.setAttribute("canEdit", canEdit);
            
            request.setAttribute(
            	    "isOwner",
            	    dao.isGroupOwner(userId, groupId)
            	);

            	request.setAttribute(
            	    "groupMembers",
            	    dao.getGroupMembers(groupId)
            	);
            	
            	String memberSearch = request.getParameter("memberSearch");

            	if (memberSearch == null) {
            	    memberSearch = "";
            	}

            	memberSearch = memberSearch.trim();

            	request.setAttribute("memberSearch", memberSearch);

            	if (dao.isGroupOwner(userId, groupId)
            	        && !memberSearch.isEmpty()
            	        && memberSearch.length() <= 45) {

            	    request.setAttribute(
            	        "userSearchResults",
            	        dao.searchUsers(userId, groupId, memberSearch)
            	    );
            	}

            request.setAttribute(
                "groupMedia",
                dao.getGroupMedia(groupId)
            );
            
            request.setAttribute(
                "groupProgress",
            	 dao.getGroupProgress(groupId)
            );
            
            request.setAttribute(
                "announcements",
            	dao.getAnnouncements(groupId)
            );

            request.setAttribute(
            	"canPostAnnouncements",
            	 dao.canPostAnnouncements(userId, groupId)
            );

			if (canEdit) {
			
			    String searchQuery = request.getParameter("search");
			
			    if (searchQuery == null) {
			        searchQuery = "";
			    }
			
			    searchQuery = searchQuery.trim();
			
			    if (searchQuery.length() > 100) {
			        searchQuery = searchQuery.substring(0, 100);
			    }
			
			    request.setAttribute("searchQuery", searchQuery);
			
			    request.setAttribute(
			        "availableMedia",
			        dao.getAvailableMedia(groupId, searchQuery)
			    );
			}


            request.getRequestDispatcher("/group-media.jsp")
                   .forward(request, response);

        } catch (IllegalArgumentException ex) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid group ID."
            );

        } catch (Exception ex) {

            throw new ServletException(
                "Unable to load groups.", ex
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null ||
                !(session.getAttribute("user_id")
                    instanceof Integer)) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );
            return;
        }

        String expectedToken =
            (String) session.getAttribute("groupCsrfToken");

        String submittedToken =
            request.getParameter("csrfToken");

        if (expectedToken == null ||
                !expectedToken.equals(submittedToken)) {

            response.sendError(
                HttpServletResponse.SC_FORBIDDEN,
                "Invalid form token."
            );
            return;
        }

        int userId =
            (Integer) session.getAttribute("user_id");

        String action = request.getParameter("action");

        try {
            // Create a new group.
            if ("create".equals(action)) {

                String name = request.getParameter("name");
                String description =
                    request.getParameter("description");

                name = name == null ? "" : name.trim();
                description = description == null
                    ? "" : description.trim();

                if (name.isEmpty() ||
                        name.length() > 45 ||
                        description.length() > 200) {

                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid group name or description."
                    );
                    return;
                }

                int groupId = dao.createGroup(
                    userId, name, description
                );

                response.sendRedirect(
                    request.getContextPath() +
                    "/groups?groupId=" + groupId
                );
                return;
            }
            
         // Delete a group.
            if ("deleteGroup".equals(action)) {

                int groupId = positiveId(
                    request.getParameter("groupId")
                );

                if (!dao.isGroupOwner(userId, groupId)) {

                    response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Only the owner can delete this group."
                    );
                    return;
                }

                if (!dao.deleteGroup(groupId)) {

                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Unable to delete group."
                    );
                    return;
                }

                response.sendRedirect(
                    request.getContextPath() + "/groups"
                );
                return;
            }

            // Add a new member.
            if ("addMember".equals(action)) {

                int groupId = positiveId(
                    request.getParameter("groupId")
                );

                if (!dao.isGroupOwner(userId, groupId)) {

                    response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Only the owner can add members."
                    );
                    return;
                }

                String username = request.getParameter("username");

                username = username == null
                    ? "" : username.trim();

                if (username.isEmpty() || username.length() > 45) {

                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Invalid username."
                    );
                    return;
                }

                boolean added = dao.addGroupMember(
                    userId, groupId, username
                );

                response.sendRedirect(
                    request.getContextPath() +
                    "/groups?groupId=" + groupId +
                    "&status=" +
                    (added ? "memberAdded" : "memberNotAdded")
                );

                return;
            }

            // Leave a group.
            if ("leaveGroup".equals(action)) {

                int groupId = positiveId(
                    request.getParameter("groupId")
                );

                if (dao.getGroupForUser(userId, groupId) == null) {

                    response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Group not found."
                    );
                    return;
                }

                if (dao.isGroupOwner(userId, groupId)) {

                    response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "The owner cannot leave their own group."
                    );
                    return;
                }

                if (!dao.leaveGroup(userId, groupId)) {

                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Unable to leave group."
                    );
                    return;
                }

                response.sendRedirect(
                    request.getContextPath() + "/groups"
                );
                return;
            }
            
            // Assign roles or remove group members.
            if ("changeRole".equals(action)
                    || "removeMember".equals(action)) {

                int groupId = positiveId(
                    request.getParameter("groupId")
                );

                int memberId = positiveId(
                    request.getParameter("memberId")
                );

                // Only the group owner can manage roles.
                if (!dao.isGroupOwner(userId, groupId)) {

                    response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "Only the owner can manage members."
                    );
                    return;
                }

                // Prevent the owner from modifying their own role.
                if (userId == memberId) {

                    response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "The owner's membership cannot be modified."
                    );
                    return;
                }

                boolean changed;
                String status;

                if ("changeRole".equals(action)) {

                    String roleName =
                        request.getParameter("roleName");

                    if (!"Member".equals(roleName)
                            && !"Moderator".equals(roleName)) {

                        response.sendError(
                            HttpServletResponse.SC_BAD_REQUEST,
                            "Invalid role."
                        );
                        return;
                    }

                    changed = dao.changeMemberRole(
                        userId, groupId, memberId, roleName
                    );

                    status = changed
                        ? "roleChanged" : "roleNotChanged";

                } else {

                    changed = dao.removeGroupMember(
                        userId, groupId, memberId
                    );

                    status = changed
                        ? "memberRemoved" : "memberNotRemoved";
                }

                response.sendRedirect(
                    request.getContextPath() +
                    "/groups?groupId=" + groupId +
                    "&status=" + status
                );

                return;
            }
            
         // Create or delete announcements.
            if ("createAnnouncement".equals(action)
                    || "deleteAnnouncement".equals(action)) {

                int groupId = positiveId(
                    request.getParameter("groupId")
                );

                // Verify that the user still belongs to the group.
                if (dao.getGroupForUser(userId, groupId) == null) {

                    response.sendRedirect(
                        request.getContextPath() +
                        "/groups?status=groupUnavailable"
                    );
                    return;
                }

                // Check announcement permissions.
                if (!dao.canPostAnnouncements(userId, groupId)) {

                    response.sendRedirect(
                        request.getContextPath() +
                        "/groups?groupId=" + groupId +
                        "&status=announcementPermissionDenied"
                    );
                    return;
                }

                boolean changed;
                String status;

                if ("createAnnouncement".equals(action)) {

                    String title = request.getParameter("title");
                    String content = request.getParameter("content");

                    title = title == null ? "" : title.trim();
                    content = content == null ? "" : content.trim();

                    boolean pinned = "true".equals(
                        request.getParameter("pinned")
                    );

                    if (title.isEmpty()
                            || title.length() > 45
                            || content.isEmpty()
                            || content.length() > 200) {

                        response.sendRedirect(
                            request.getContextPath() +
                            "/groups?groupId=" + groupId +
                            "&status=invalidAnnouncement"
                        );
                        return;
                    }

                    changed = dao.createAnnouncement(
                        userId, groupId, title, content, pinned
                    );

                    status = changed
                        ? "announcementCreated"
                        : "announcementFailed";

                } else {

                    int announcementId = positiveId(
                        request.getParameter("announcementId")
                    );

                    changed = dao.deleteAnnouncement(
                        userId, groupId, announcementId
                    );

                    status = changed
                        ? "announcementDeleted"
                        : "announcementFailed";
                }

                response.sendRedirect(
                    request.getContextPath() +
                    "/groups?groupId=" + groupId +
                    "&status=" + status
                );

                return;
            }

            // Only add and remove are valid here.
            if (!"add".equals(action) &&
                    !"remove".equals(action)) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Unknown action."
                );
                return;
            }

            int groupId = positiveId(
                request.getParameter("groupId")
            );

            int mediaId = positiveId(
                request.getParameter("mediaId")
            );

            // Verify that this group is visible to the user.
            if (dao.getGroupForUser(userId, groupId) == null) {

                response.sendRedirect(
                    request.getContextPath() +
                    "/groups?status=groupUnavailable"
                );
                return;
            }

            // Only authorized users can change group media.
            if (!dao.canEditGroupMedia(userId, groupId)) {

                response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "You cannot edit this group's media."
                );
                return;
            }

            boolean changed;

            if ("add".equals(action)) {
                changed = dao.addMedia(
                    userId, groupId, mediaId
                );
            } else {
                changed = dao.removeMedia(
                    userId, groupId, mediaId
                );
            }

            String status;

            if ("add".equals(action)) {
                status = changed ? "added" : "already";
            } else {
                status = changed ? "removed" : "missing";
            }

            response.sendRedirect(
                request.getContextPath() +
                "/groups?groupId=" + groupId +
                "&status=" + status
            );

        } catch (IllegalArgumentException ex) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid ID."
            );

        } catch (Exception ex) {

            throw new ServletException(
                "Unable to change group media.", ex
            );
        }
    }

    // Check that IDs are positive integers.
    private int positiveId(String value) {

        try {
            int id = Integer.parseInt(value);

            if (id > 0) {
                return id;
            }

        } catch (NumberFormatException ex) {
            // Invalid ID handled below.
        }

        throw new IllegalArgumentException(
            "ID must be positive."
        );
    }
}
