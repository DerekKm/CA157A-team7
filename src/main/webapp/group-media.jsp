
<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"
         session="false" %>
<%@ page import="java.util.List" %>
<%@ page import="samepage.GroupDAO.GroupInfo" %>
<%@ page import="samepage.Media" %>
<%@ page import="jakarta.servlet.http.HttpSession" %>
<%@ page import="samepage.GroupDAO.GroupMember" %>
<%@ page import="samepage.GroupDAO.UserSearchResult" %>
<%@ page import="samepage.GroupDAO.MemberProgress" %>
<%@ page import="samepage.GroupDAO.Announcement" %>

<%!
    private String escapeHtml(String value) {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
%>

<%
    String ctx = request.getContextPath();

    GroupInfo group =
        (GroupInfo) request.getAttribute("group");
    

	String searchQuery =
	    (String) request.getAttribute("searchQuery");
	
	if (searchQuery == null) {
	    searchQuery = "";
	}
	
	boolean searching = !searchQuery.isBlank();


    List<Media> groupMedia =
        (List<Media>) request.getAttribute("groupMedia");
    
    List<MemberProgress> groupProgress =
    	    (List<MemberProgress>)
    	        request.getAttribute("groupProgress");
    
  	List<Announcement> announcements =
    	    (List<Announcement>)
    	        request.getAttribute("announcements");

    boolean canPostAnnouncements =
    	    Boolean.TRUE.equals(
    	        request.getAttribute("canPostAnnouncements")
    	    );

    List<Media> availableMedia =
        (List<Media>) request.getAttribute("availableMedia");

    boolean canEdit =
        Boolean.TRUE.equals(request.getAttribute("canEdit"));
    
    boolean isOwner =
    	    Boolean.TRUE.equals(request.getAttribute("isOwner"));

    List<GroupMember> groupMembers =
    	   (List<GroupMember>) request.getAttribute("groupMembers");
    String memberSearch =
    	    (String) request.getAttribute("memberSearch");

    	if (memberSearch == null) {
    	    memberSearch = "";
    	}

    	List<UserSearchResult> userSearchResults =
    	    (List<UserSearchResult>)
    	        request.getAttribute("userSearchResults");

    HttpSession activeSession = request.getSession(false);
    int currentUserId =
    	    (Integer) activeSession.getAttribute("user_id");

    String csrf = (String)
        activeSession.getAttribute("groupCsrfToken");

    String status = request.getParameter("status");
    String message = null;

    if ("added".equals(status)) {
        message = "Media added successfully.";
    }
    if ("already".equals(status)) {
        message = "This media is already shared or unavailable.";
    }
    if ("removed".equals(status)) {
        message = "Media removed successfully.";
    }
    if ("missing".equals(status)) {
        message = "Media was not found in the group.";
    }
    if ("memberAdded".equals(status)) {
        message = "Member added successfully.";
    }

    if ("memberNotAdded".equals(status)) {
        message = "User not found or already in this group.";
    }
    if ("roleChanged".equals(status)) {
        message = "Member role updated successfully.";
    }

    if ("roleNotChanged".equals(status)) {
        message = "Unable to update member role.";
    }

    if ("memberRemoved".equals(status)) {
        message = "Member removed successfully.";
    }

    if ("memberNotRemoved".equals(status)) {
        message = "Unable to remove member.";
    }
    if ("permissionDenied".equals(status)) {
        message = "You no longer have permission to edit this group's media.";
    }
    if ("announcementCreated".equals(status)) {
        message = "Announcement posted successfully.";
    }

    if ("announcementDeleted".equals(status)) {
        message = "Announcement deleted successfully.";
    }

    if ("announcementFailed".equals(status)) {
        message = "Unable to complete announcement action.";
    }

    if ("invalidAnnouncement".equals(status)) {
        message = "Please enter a valid announcement title and content.";
    }

    if ("announcementPermissionDenied".equals(status)) {
        message = "You no longer have permission to manage announcements.";
    }
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title><%= escapeHtml(group.name()) %> — SamePage</title>

    <link rel="stylesheet"
          href="<%= ctx %>/css/styles.css">
    <link rel="stylesheet"
      href="<%= ctx %>/css/media-covers.css">

    <style>
        .gm-main {
            min-height: 80vh;
            padding: 65px 0 100px;
        }

        .gm-back {
            display: inline-block;
            color: var(--accent);
            margin-bottom: 25px;
            font-weight: 700;
        }

        .gm-main h1 {
            font-size: 44px;
            margin-bottom: 12px;
        }

        .gm-description,
        .gm-permission {
            color: var(--muted);
            margin-bottom: 22px;
        }

        .gm-notice {
            border: 1px solid var(--accent);
            border-radius: 9px;
            padding: 14px;
            margin-bottom: 24px;
        }

        .gm-editor {
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 15px;
            padding: 25px;
            margin: 25px 0 40px;
        }

        .gm-editor h2 {
            margin-bottom: 16px;
        }

        .gm-search {
            width: 100%;
            padding: 14px;
            background: var(--surface-2);
            color: var(--text);
            border: 1px solid var(--border);
            border-radius: 9px;
            font: inherit;
            margin-bottom: 15px;
        }

        .gm-count {
            color: var(--muted);
            font-size: 14px;
            margin-bottom: 12px;
        }

        .gm-search-results {
            max-height: 370px;
            overflow-y: auto;
            display: flex;
            flex-direction: column;
            gap: 10px;
        }

        .gm-result {
            background: var(--surface-2);
            border: 1px solid var(--border);
            border-radius: 10px;
            padding: 15px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 20px;
        }

        .gm-result[hidden] {
            display: none;
        }

        .gm-result h3 {
            font-size: 16px;
            margin-bottom: 5px;
        }

        .gm-meta {
            font-size: 13px;
            color: var(--muted);
        }

        .gm-result .sp-btn {
            padding: 10px 15px;
        }

        .gm-no-results {
            color: var(--muted);
            padding: 15px 0;
        }

        .gm-grid {
            display: grid;
            grid-template-columns:
                repeat(auto-fill, minmax(260px, 1fr));
            gap: 20px;
            margin-top: 20px;
        }

        .gm-card {
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 15px;
            padding: 24px;
            display: flex;
            flex-direction: column;
            gap: 10px;
        }

        .gm-card h3 {
            font-size: 20px;
        }

        .gm-card form {
            margin-top: auto;
            padding-top: 15px;
        }

        .gm-remove {
            background: transparent;
            color: #ffb2b2;
            border: 1px solid #865252;
            border-radius: 9px;
            padding: 10px 15px;
            cursor: pointer;
            font: inherit;
        }

        .gm-empty {
            color: var(--muted);
            padding: 25px;
            border: 1px dashed var(--border);
            border-radius: 12px;
        }

        @media (max-width: 600px) {
            .gm-result {
                align-items: flex-start;
                flex-direction: column;
            }
        }
        
        .gm-members {
		    background: var(--surface);
		    border: 1px solid var(--border);
		    border-radius: 16px;
		    padding: 25px;
		    margin-bottom: 30px;
		}
		
		.gm-members h2 {
		    margin-bottom: 18px;
		}
		
		.gm-member-row {
		    display: flex;
		    align-items: center;
		    justify-content: space-between;
		    padding: 12px 0;
		    border-bottom: 1px solid var(--border);
		}
		
		.gm-member-role {
		    color: var(--muted);
		    font-size: 14px;
		}
		
		.gm-add-member {
		    display: flex;
		    flex-wrap: wrap;
		    gap: 12px;
		    margin-top: 20px;
		}
		
		.gm-add-member input {
		    flex: 1;
		    min-width: 180px;
		}
		
		.gm-group-actions {
		    display: flex;
		    gap: 12px;
		    margin-top: 20px;
		}
		
		.gm-danger-btn {
		    background: transparent;
		    border: 1px solid #ef4444;
		    color: #ef4444;
		    padding: 10px 18px;
		    border-radius: 8px;
		    font-weight: 600;
		    cursor: pointer;
		}
		
		.gm-danger-btn:hover {
		    background: #ef4444;
		    color: white;
		}
        
        .gm-progress {
		    border-top: 1px solid var(--border);
		    padding-top: 14px;
		    margin-top: 8px;
		}
		
		.gm-progress summary {
		    cursor: pointer;
		    color: var(--accent);
		    font-size: 14px;
		    font-weight: 600;
		}
		
		.gm-progress-row {
		    display: flex;
		    justify-content: space-between;
		    align-items: flex-start;
		    flex-wrap: wrap;
		    gap: 8px;
		    padding: 12px 0;
		    border-bottom: 1px solid var(--border);
		    overflow-wrap: anywhere;
		}
		
		.gm-progress-row:last-child {
		    border-bottom: none;
		}
		
		.gm-progress-name {
		    font-size: 14px;
		    font-weight: 600;
		}
		
		.gm-progress-detail {
		    color: var(--muted);
		    font-size: 12px;
		    margin-top: 4px;
		}
		
		.gm-progress-status {
		    color: var(--accent);
		    font-size: 12px;
		}
		
		.gm-member-controls {
		    display: flex;
		    flex-wrap: wrap;
		    align-items: center;
		    gap: 10px;
		}
		
		.gm-role-form {
		    display: flex;
		    align-items: center;
		    gap: 8px;
		}
		
		.gm-role-select {
		    background: var(--surface);
		    color: inherit;
		    border: 1px solid var(--border);
		    border-radius: 8px;
		    padding: 10px 12px;
		    font-size: 14px;
		    cursor: pointer;
		}
		
		.gm-member-row {
		    flex-wrap: wrap;
		    gap: 12px;
		}
		
		.gm-announcements {
		    background: var(--surface);
		    border: 1px solid var(--border);
		    border-radius: 16px;
		    padding: 25px;
		    margin-bottom: 30px;
		}
		
		.gm-announcements h2 {
		    margin-bottom: 18px;
		}
		
		.gm-announcement-card {
		    background: var(--surface-2);
		    border: 1px solid var(--border);
		    border-radius: 10px;
		    padding: 18px;
		    margin-bottom: 14px;
		    overflow-wrap: anywhere;
		}
		
		.gm-announcement-pinned {
		    border-left: 3px solid var(--accent);
		}
		
		.gm-announcement-pin {
		    color: var(--accent);
		    font-size: 12px;
		    font-weight: 600;
		    margin-bottom: 8px;
		}
		
		.gm-announcement-content {
		    margin: 10px 0;
		    white-space: pre-wrap;
		}
		
		.gm-announcement-meta {
		    color: var(--muted);
		    font-size: 12px;
		    margin-bottom: 12px;
		}
		
		.gm-announcement-form {
		    display: flex;
		    flex-direction: column;
		    gap: 12px;
		    border-top: 1px solid var(--border);
		    padding-top: 20px;
		    margin-top: 20px;
		}
		
		.gm-announcement-form input[type="text"],
		.gm-announcement-form textarea {
		    width: 100%;
		    box-sizing: border-box;
		    background: var(--surface-2);
		    color: inherit;
		    border: 1px solid var(--border);
		    border-radius: 8px;
		    padding: 12px;
		    font: inherit;
		}
		
		.gm-announcement-form textarea {
		    min-height: 100px;
		    resize: vertical;
		}
		
		.gm-announcement-form label {
		    display: flex;
		    align-items: center;
		    gap: 8px;
		}
		
		.gm-announcement-form button {
		    align-self: flex-start;
		}
		        
    </style>
</head>

<body class="sp-page">

    <!-- NAVIGATION -->
    <header class="sp-header">
        <div class="sp-shell sp-nav">

            <a class="sp-brand"
               href="<%= ctx %>/index.jsp">
                <span class="sp-brand-mark">S</span>
                SamePage<span class="sp-brand-dot">.</span>
            </a>

            <nav class="sp-links">
                <a href="<%= ctx %>/index.jsp">Home</a>
                <a href="<%= ctx %>/media">Browse</a>
                <a href="<%= ctx %>/groups">Groups</a>
                <a href="<%= ctx %>/friends">Friends</a>
                <a href="<%= ctx %>/profile">Profile</a>
            </nav>

            <!-- TOP-RIGHT ACCOUNT BUTTONS -->
            <div class="sp-account">

                <a class="sp-btn sp-btn-outline"
                   href="<%= ctx %>/my-list">
                    My List
                </a>

                <form action="<%= ctx %>/logout"
                      method="post">
                    <button class="sp-btn sp-btn-small"
                            type="submit">
                        Log Out
                    </button>
                </form>

            </div>

        </div>
    </header>

    <main class="gm-main">
        <div class="sp-shell">

            <a class="gm-back"
               href="<%= ctx %>/groups">
                ← Back to My Groups
            </a>

            <p class="sp-kicker">GROUP MEDIA</p>

            <h1>
                <%= escapeHtml(group.name()) %>
            </h1>

            <p class="gm-description">
                <%= escapeHtml(group.description()) %>
            </p>

            <p class="gm-permission">
                <% if (canEdit) { %>
                    You can add and remove shared media.
                <% } else { %>
                    You can view shared media,
                    but cannot edit this group's list.
                <% } %>
            </p>

            <!-- STATUS MESSAGE -->
            <% if (message != null) { %>
                <p class="gm-notice" role="status">
                    <%= escapeHtml(message) %>
                </p>
            <% } %>
            
            <!-- GROUP ANNOUNCEMENTS -->
			<section class="gm-announcements">
			
			    <h2>Announcements</h2>
			
			    <% if (announcements == null
			            || announcements.isEmpty()) { %>
			
			        <p class="gm-member-role">
			            No announcements yet.
			        </p>
			
			    <% } else { %>
			
			        <% for (Announcement a : announcements) { %>
			
			            <div class="gm-announcement-card
			                <%= a.pinned()
			                    ? "gm-announcement-pinned" : "" %>">
			
			                <% if (a.pinned()) { %>
			
			                    <div class="gm-announcement-pin">
			                        &#128204; Pinned
			                    </div>
			
			                <% } %>
			
			                <h3>
			                    <%= escapeHtml(a.title()) %>
			                </h3>
			
			                <p class="gm-announcement-content"><%= escapeHtml(a.content()) %></p>
			
			                <div class="gm-announcement-meta">
			
			                    Posted by
			                    <%= escapeHtml(a.username()) %>
			
			                    <% if (a.createdAt() != null) { %>
			
			                        &middot;
			
			                        <%= a.createdAt().toLocalDateTime()
			                            .format(
			                                java.time.format.DateTimeFormatter
			                                    .ofPattern("MMM d, yyyy h:mm a")
			                            ) %>
			
			                    <% } %>
			
			                </div>
			
			                <% if (canPostAnnouncements
			                        && (isOwner
			                            || currentUserId == a.authorId())) { %>
			
			                    <!-- DELETE ANNOUNCEMENT -->
			                    <form action="<%= ctx %>/groups"
			                          method="post"
			                          onsubmit="return confirm(
			                              'Delete this announcement?'
			                          );">
			
			                        <input type="hidden"
			                               name="csrfToken"
			                               value="<%= escapeHtml(csrf) %>">
			
			                        <input type="hidden"
			                               name="action"
			                               value="deleteAnnouncement">
			
			                        <input type="hidden"
			                               name="groupId"
			                               value="<%= group.groupId() %>">
			
			                        <input type="hidden"
			                               name="announcementId"
			                               value="<%= a.announcementId() %>">
			
			                        <button class="gm-danger-btn"
			                                type="submit">
			                            Delete
			                        </button>
			
			                    </form>
			
			                <% } %>
			
			            </div>
			
			        <% } %>
			
			    <% } %>
			
			    <% if (canPostAnnouncements) { %>
			
			        <!-- CREATE ANNOUNCEMENT -->
			        <form class="gm-announcement-form"
			              action="<%= ctx %>/groups"
			              method="post">
			
			            <h3>Create Announcement</h3>
			
			            <input type="hidden"
			                   name="csrfToken"
			                   value="<%= escapeHtml(csrf) %>">
			
			            <input type="hidden"
			                   name="action"
			                   value="createAnnouncement">
			
			            <input type="hidden"
			                   name="groupId"
			                   value="<%= group.groupId() %>">
			
			            <input type="text"
			                   name="title"
			                   placeholder="Announcement title"
			                   maxlength="45"
			                   required>
			
			            <textarea name="content"
			                      placeholder="Write your announcement..."
			                      maxlength="200"
			                      required></textarea>
			
			            <label>
			                <input type="checkbox"
			                       name="pinned"
			                       value="true">
			
			                Pin announcement
			            </label>
			
			            <button class="sp-btn" type="submit">
			                Post Announcement
			            </button>
			
			        </form>
			
			    <% } %>
			
			</section>
            <!-- GROUP MEMBERS -->
			<section class="gm-members">
			
			    <h2>
			        Group Members
			        (<%= groupMembers == null
			            ? 0 : groupMembers.size() %>)
			    </h2>
			
			    <% if (groupMembers != null) { %>
			
			        <% for (GroupMember member : groupMembers) { %>
			
			            <div class="gm-member-row">
			
			                <strong>
			                    <%= escapeHtml(member.username()) %>
			                </strong>
			
			                	<div class="gm-member-controls">

							    <span class="gm-member-role">
							        <%= escapeHtml(member.roleName()) %>
							    </span>
							
							    <% if (isOwner && !member.owner()) { %>
							
							        <!-- CHANGE MEMBER ROLE -->
							        <form class="gm-role-form"
							              action="<%= ctx %>/groups"
							              method="post">
							
							            <input type="hidden"
							                   name="csrfToken"
							                   value="<%= escapeHtml(csrf) %>">
							
							            <input type="hidden"
							                   name="action"
							                   value="changeRole">
							
							            <input type="hidden"
							                   name="groupId"
							                   value="<%= group.groupId() %>">
							
							            <input type="hidden"
							                   name="memberId"
							                   value="<%= member.userId() %>">
							
							            <select class="gm-role-select"
							                    name="roleName">
							
							                <option value="Member"
							                    <%= "Member".equals(member.roleName())
							                        ? "selected" : "" %>>
							                    Member
							                </option>
							
							                <option value="Moderator"
							                    <%= "Moderator".equals(member.roleName())
							                        ? "selected" : "" %>>
							                    Moderator
							                </option>
							
							            </select>
							
							            <button class="sp-btn" type="submit">
							                Save
							            </button>
							
							        </form>
							
							        <!-- REMOVE MEMBER -->
							        <form action="<%= ctx %>/groups"
							              method="post"
							              onsubmit="return confirm(
							                  'Remove this member from the group?'
							              );">
							
							            <input type="hidden"
							                   name="csrfToken"
							                   value="<%= escapeHtml(csrf) %>">
							
							            <input type="hidden"
							                   name="action"
							                   value="removeMember">
							
							            <input type="hidden"
							                   name="groupId"
							                   value="<%= group.groupId() %>">
							
							            <input type="hidden"
							                   name="memberId"
							                   value="<%= member.userId() %>">
							
							            <button class="gm-danger-btn"
							                    type="submit">
							                Remove
							            </button>
							
							        </form>
							
							    <% } %>
							
							</div>
			
			            </div>
			
			        <% } %>
			
			    <% } %>
			
			    <% if (isOwner) { %>
			
			        <!-- SEARCH FOR MEMBERS -->
					<form class="gm-add-member"
					      action="<%= ctx %>/groups"
					      method="get">
					
					    <input type="hidden"
					           name="groupId"
					           value="<%= group.groupId() %>">
					
					    <input class="gm-search"
					           type="text"
					           name="memberSearch"
					           value="<%= escapeHtml(memberSearch) %>"
					           placeholder="Search by name or username..."
					           maxlength="45"
					           required>
					
					    <button class="sp-btn" type="submit">
					        Search
					    </button>
					
					</form>
					
					<!-- USER SEARCH RESULTS -->
					<% if (!memberSearch.isEmpty()
					        && userSearchResults != null) { %>
					
					    <h3 style="margin-top: 20px;">
					        Search Results
					    </h3>
					
					    <% if (userSearchResults.isEmpty()) { %>
					
					        <p class="gm-member-role">
					            No matching users found.
					        </p>
					
					    <% } %>
					
					    <% for (UserSearchResult result : userSearchResults) { %>
					
					        <div class="gm-member-row">
					
					            <div>
					                <strong>
					                    <%= escapeHtml(result.displayName()) %>
					                </strong>
					
					                <div class="gm-member-role">
					                    @<%= escapeHtml(result.username()) %>
					                </div>
					            </div>
					
					            <form action="<%= ctx %>/groups"
					                  method="post">
					
					                <input type="hidden"
					                       name="csrfToken"
					                       value="<%= escapeHtml(csrf) %>">
					
					                <input type="hidden"
					                       name="action"
					                       value="addMember">
					
					                <input type="hidden"
					                       name="groupId"
					                       value="<%= group.groupId() %>">
					
					                <input type="hidden"
					                       name="username"
					                       value="<%= escapeHtml(result.username()) %>">
					
					                <button class="sp-btn" type="submit">
					                    + Add
					                </button>
					
					            </form>
					
					        </div>
					
					    <% } %>
					
					<% } %>
			
			        <!-- DELETE GROUP -->
			        <div class="gm-group-actions">
			
			            <form action="<%= ctx %>/groups"
			                  method="post"
			                  onsubmit="return confirm(
			                      'Delete this group and all its shared content?'
			                  );">
			
			                <input type="hidden"
			                       name="csrfToken"
			                       value="<%= escapeHtml(csrf) %>">
			
			                <input type="hidden"
			                       name="action"
			                       value="deleteGroup">
			
			                <input type="hidden"
			                       name="groupId"
			                       value="<%= group.groupId() %>">
			
			                <button class="gm-danger-btn"
			                        type="submit">
			                    Delete Group
			                </button>
			
			            </form>
			
			        </div>
			
			    <% } else { %>
			
			        <!-- LEAVE GROUP -->
			        <div class="gm-group-actions">
			
			            <form action="<%= ctx %>/groups"
			                  method="post"
			                  onsubmit="return confirm(
			                      'Are you sure you want to leave this group?'
			                  );">
			
			                <input type="hidden"
			                       name="csrfToken"
			                       value="<%= escapeHtml(csrf) %>">
			
			                <input type="hidden"
			                       name="action"
			                       value="leaveGroup">
			
			                <input type="hidden"
			                       name="groupId"
			                       value="<%= group.groupId() %>">
			
			                <button class="gm-danger-btn"
			                        type="submit">
			                    Leave Group
			                </button>
			
			            </form>
			
			        </div>
			
			    <% } %>
			
			</section>

            <!-- SEARCH AND ADD MEDIA -->
            
			<% if (canEdit) { %>
			
			    <section class="gm-editor">
			
			        <h2>Add Media to This Group</h2>
			
			        <!-- SEARCH FORM -->
			        <form action="<%= ctx %>/groups" method="get">
			
			            <input type="hidden"
			                   name="groupId"
			                   value="<%= group.groupId() %>">
			
			            <input
			                class="gm-search"
			                type="search"
			                name="search"
			                maxlength="100"
			                placeholder="Search title, creator, series, or type..."
			                value="<%= escapeHtml(searchQuery) %>">
			
			            <button class="sp-btn" type="submit">
			                Search
			            </button>
			
			        </form>
			
			        <p class="gm-count" style="margin-top: 18px;">
			
			            <% if (searching) { %>
			
			                Showing up to 20 matching titles.
			                Found <%= availableMedia.size() %> results.
			
			            <% } else { %>
			
			                Showing the first 5 available titles.
			                Search to find more.
			
			            <% } %>
			
			        </p>
			
			        <!-- SEARCH RESULTS -->
			        <% if (availableMedia == null ||
			               availableMedia.isEmpty()) { %>
			
			            <p class="gm-no-results">
			
			                <% if (searching) { %>
			                    No matching media found.
			                <% } else { %>
			                    No additional media available.
			                <% } %>
			
			            </p>
			
			        <% } else { %>
			
			            <div class="gm-search-results">
			
			                <% for (Media media : availableMedia) { %>
			
			                    <div class="gm-result">
			
			                        <div>
			                            <h3>
			                                <%= escapeHtml(media.getTitle()) %>
			                            </h3>
			
			                            <p class="gm-meta">
			                                <%= escapeHtml(media.getMediaType()) %>
			                                ·
			                                <%= escapeHtml(media.getCreator()) %>
			                            </p>

                                        <p class="gm-meta">
                                            Genre: <%= escapeHtml(media.getGenre()) %>
                                        </p>
			                        </div>
			
			                        <!-- ADD MEDIA -->
			                        <form action="<%= ctx %>/groups"
			                              method="post">
			
			                            <input type="hidden"
			                                   name="csrfToken"
			                                   value="<%= escapeHtml(csrf) %>">
			
			                            <input type="hidden"
			                                   name="action"
			                                   value="add">
			
			                            <input type="hidden"
			                                   name="groupId"
			                                   value="<%= group.groupId() %>">
			
			                            <input type="hidden"
			                                   name="mediaId"
			                                   value="<%= media.getMediaId() %>">
			
			                            <button class="sp-btn" type="submit">
			                                + Add
			                            </button>
			
			                        </form>
			
			                    </div>
			
			                <% } %>
			
			            </div>
			
			        <% } %>
			
			    </section>
			
			<% } %>
            

            <!-- GROUP'S SHARED MEDIA -->
            <h2>
                Shared Media (<%= groupMedia.size() %>)
            </h2>

            <% if (groupMedia.isEmpty()) { %>

                <p class="gm-empty">
                    No media has been shared with this
                    group yet.
                </p>

            <% } else { %>

                <div class="gm-grid">

                    <% for (Media media : groupMedia) { %>

                        <article class="gm-card">
                        <%
						    String cover = media.getCoverImageUrl();
						
						    if (cover == null ||
						        !cover.matches("/covers/[a-zA-Z0-9._-]+\\.(jpg|jpeg|png|webp|svg)")) {
						
						        cover = "/covers/placeholder.svg";
						    }
						%>
						
						<img class="sp-media-cover"
						     src="<%= ctx %><%= escapeHtml(cover) %>"
						     alt="Cover for <%= escapeHtml(media.getTitle()) %>"
						     loading="lazy"
						     width="200"
						     height="300"
						     data-fallback="<%= ctx %>/covers/placeholder.svg"
						     onerror="this.onerror=null;this.src=this.dataset.fallback;">

                            <h3>
                                <%= escapeHtml(media.getTitle()) %>
                            </h3>

                            <p class="gm-meta">
                                <%= escapeHtml(media.getMediaType()) %>
                                ·
                                <%= escapeHtml(media.getCreator()) %>
                            </p>

                            <p class="gm-meta">
                                <%= escapeHtml(media.getDescription()) %>
                            </p>

                            <p class="gm-meta">
                                Genre: <%= escapeHtml(media.getGenre()) %>
                                
                            </p>
                            <!-- GROUP MEMBER PROGRESS -->
							<details class="gm-progress">
							
							    <summary>
							        View Member Progress
							        (<%= groupMembers == null
							            ? 0 : groupMembers.size() %>)
							    </summary>
							
							    <% if (groupProgress != null) { %>
							
							        <% for (MemberProgress progress : groupProgress) { %>
							
							            <% if (progress.mediaId() != media.getMediaId()) {
							                continue;
							            } %>
							
							            <div class="gm-progress-row">
							
							                <div>
							
							                    <div class="gm-progress-name">
							                        <%= escapeHtml(progress.username()) %>
							                    </div>
							
							                    <% if (progress.tracking()) { %>
							
							                        <div class="gm-progress-detail">
							
							                            Season:
							                            <%= progress.season() == null
							                                ? "—" : progress.season() %>
							
							                            ·
							
							                            Episode / Chapter:
							                            <%= progress.unit() == null
							                                || progress.unit().isBlank()
							                                ? "—"
							                                : escapeHtml(progress.unit()) %>
							
							                        </div>
							
							                    <% } else { %>
							
							                        <div class="gm-progress-detail">
							                            Not added to My List
							                        </div>
							
							                    <% } %>
							
							                </div>
							
							                <span class="gm-progress-status">
							
							                    <% if (!progress.tracking()) { %>
							
							                        Not tracking
							
							                    <% } else if (progress.status() == null
							                            || progress.status().isBlank()) { %>
							
							                        Status not set
							
							                    <% } else { %>
							
							                        <%= escapeHtml(progress.status()) %>
							
							                    <% } %>
							
							                </span>
							
							            </div>
							
							        <% } %>
							
							    <% } %>
							
							</details>

                            <p class="gm-meta">
                                <a href="<%= ctx %>/discussions?groupId=<%= group.groupId() %>&mediaId=<%= media.getMediaId() %>">
                                    Open Discussions
                                </a>
                            </p>
                            <!-- GROUP MEMBER PROGRESS -->
							<details class="gm-progress">
							
							    <summary>
							        View Member Progress
							        (<%= groupMembers == null
							            ? 0 : groupMembers.size() %>)
							    </summary>
							
							    <% if (groupProgress != null) { %>
							
							        <% for (MemberProgress progress : groupProgress) { %>
							
							            <% if (progress.mediaId() != media.getMediaId()) {
							                continue;
							            } %>
							
							            <div class="gm-progress-row">
							
							                <div>
							
							                    <div class="gm-progress-name">
							                        <%= escapeHtml(progress.username()) %>
							                    </div>
							
							                    <% if (progress.tracking()) { %>
							
							                        <div class="gm-progress-detail">
							
							                            Season:
							                            <%= progress.season() == null
							                                ? "—" : progress.season() %>
							
							                            ·
							
							                            Episode / Chapter:
							                            <%= progress.unit() == null
							                                || progress.unit().isBlank()
							                                ? "—"
							                                : escapeHtml(progress.unit()) %>
							
							                        </div>
							
							                    <% } else { %>
							
							                        <div class="gm-progress-detail">
							                            Not added to My List
							                        </div>
							
							                    <% } %>
							
							                </div>
							
							                <span class="gm-progress-status">
							
							                    <% if (!progress.tracking()) { %>
							
							                        Not tracking
							
							                    <% } else if (progress.status() == null
							                            || progress.status().isBlank()) { %>
							
							                        Status not set
							
							                    <% } else { %>
							
							                        <%= escapeHtml(progress.status()) %>
							
							                    <% } %>
							
							                </span>
							
							            </div>
							
							        <% } %>
							
							    <% } %>
							
							</details>

                            <% if (canEdit) { %>

                                <form action="<%= ctx %>/groups"
                                      method="post">

                                    <input type="hidden"
                                           name="csrfToken"
                                           value="<%= escapeHtml(csrf) %>">

                                    <input type="hidden"
                                           name="action"
                                           value="remove">

                                    <input type="hidden"
                                           name="groupId"
                                           value="<%= group.groupId() %>">

                                    <input type="hidden"
                                           name="mediaId"
                                           value="<%= media.getMediaId() %>">

                                    <button class="gm-remove"
                                            type="submit">
                                        Remove from Group
                                    </button>

                                </form>

                            <% } %>

                        </article>

                    <% } %>

                </div>

            <% } %>

        </div>
    </main>

    <footer class="sp-footer">
        <div class="sp-shell sp-footer-inner">
            <span class="sp-brand">SamePage.</span>
            <span>© 2026 SamePage · CS157A Team 7</span>
        </div>
    </footer>

	<script src="<%= ctx %>/js/scroll-restore.js"></script>
</body>
</html>
