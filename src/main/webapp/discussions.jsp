<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<%@ page import="java.util.List,java.util.Set" %>
<%@ page import="samepage.DiscussionThread,samepage.DiscussionMessage,samepage.GroupDAO.GroupInfo" %>
<%@ page import="jakarta.servlet.http.HttpSession" %>

<%!
    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;")
            .replace(">", "&gt;").replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
%>
<%
    String ctx = request.getContextPath();
    GroupInfo group = (GroupInfo) request.getAttribute("group");
    int groupId = (Integer) request.getAttribute("groupId");
    Integer selectedMediaId = (Integer) request.getAttribute("selectedMediaId");
    String csrf = (String) request.getAttribute("csrf");
    int currentUserId = (Integer) request.getAttribute("currentUserId");
    boolean canCreate = Boolean.TRUE.equals(request.getAttribute("canCreateThreads"));
    boolean canModerate = Boolean.TRUE.equals(request.getAttribute("canModerate"));
    List<DiscussionThread> threads = (List<DiscussionThread>) request.getAttribute("threads");
    DiscussionThread selected = (DiscussionThread) request.getAttribute("selectedThread");
    List<DiscussionMessage> messages = (List<DiscussionMessage>) request.getAttribute("messages");
    Set<Integer> visibleThreads = (Set<Integer>) request.getAttribute("visibleThreadIds");
    Set<Integer> visibleMessages = (Set<Integer>) request.getAttribute("visibleMessageIds");
    boolean selectedVisible = selected == null ||
        (visibleThreads != null && visibleThreads.contains(selected.getThreadId()));
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Discussions — SamePage</title>
    <link rel="stylesheet" href="<%= ctx %>/css/styles.css">
    <style>
        .discussion-main { padding: 55px 0 100px; }
        .discussion-layout { display:grid; grid-template-columns: minmax(230px, .8fr) minmax(0, 1.5fr); gap:22px; }
        .discussion-panel { background:var(--surface); border:1px solid var(--border); border-radius:16px; padding:24px; }
        .discussion-panel h1,.discussion-panel h2 { margin-bottom:12px; }
        .discussion-muted { color:var(--muted); }
        .discussion-item { display:block; padding:15px; margin:12px 0; border:1px solid var(--border); border-radius:11px; background:var(--surface-2); }
        .discussion-item:hover,.discussion-item.active { border-color:var(--accent); }
        .discussion-item h3 { margin-bottom:5px; }
        .discussion-form input,.discussion-form textarea { width:100%; padding:11px; margin:7px 0 13px; color:var(--text); background:var(--bg); border:1px solid var(--border); border-radius:8px; }
        .discussion-form textarea { min-height:110px; resize:vertical; }
        .discussion-form label { color:var(--muted); font-size:14px; }
        .discussion-message { padding:16px 0; border-bottom:1px solid var(--border); }
        .discussion-message:last-child { border-bottom:0; }
        .discussion-actions { display:flex; gap:8px; margin-top:10px; }
        .discussion-actions form { margin:0; }
        .discussion-danger {
		    color: #ff8f9a;
		    background: rgba(255, 100, 115, 0.08);
		    border: none;
		    border-radius: 8px;
		    padding: 8px 14px;
		    font-size: 13px;
		    font-weight: 600;
		    cursor: pointer;
		    transition: 0.2s ease;
		}
		
		.discussion-danger:hover {
		    background: rgba(255, 100, 115, 0.18);
		}
        .discussion-spoiler { color:#ffcf77; }
        @media(max-width:760px) { .discussion-layout { grid-template-columns:1fr; } }
        .discussion-form .discussion-checkbox {
		    display: flex;
		    align-items: center;
		    gap: 10px;
		    margin: 8px 0 18px;
		    cursor: pointer;
		}
		
		.discussion-form .discussion-checkbox input {
		    width: 17px;
		    height: 17px;
		    margin: 0;
		    padding: 0;
		    accent-color: var(--accent);
		}
    </style>
</head>
<body class="sp-page">
<header class="sp-header">
    <div class="sp-shell sp-nav">
        <a class="sp-brand" href="<%= ctx %>/index.jsp">SamePage.</a>
        <nav class="sp-links">
            <a href="<%= ctx %>/index.jsp">Home</a>
            <a href="<%= ctx %>/media">Browse</a>
            <a href="<%= ctx %>/groups">Groups</a>
            <a href="<%= ctx %>/friends">Friends</a>
            <a href="<%= ctx %>/profile">Profile</a>
        </nav>
    </div>
</header>

<main class="sp-shell discussion-main">
    <p class="discussion-muted">GROUP DISCUSSIONS</p>
    <h1><%= escapeHtml(group.name()) %></h1>
    <p class="discussion-muted"><%= escapeHtml(group.description()) %></p>
    <p><a href="<%= ctx %>/groups?groupId=<%= groupId %>">← Back to group</a></p>

    <div class="discussion-layout">
        <section class="discussion-panel">
            <h2>Discussions</h2>
            <% if (threads == null || threads.isEmpty()) { %>
                <p class="discussion-muted">No discussions yet.</p>
            <% } else { for (DiscussionThread thread : threads) {
                boolean visible = visibleThreads != null && visibleThreads.contains(thread.getThreadId());
            %>
                <a class="discussion-item <%= selected != null && selected.getThreadId() == thread.getThreadId() ? "active" : "" %>"
                   href="<%= ctx %>/discussions?groupId=<%= groupId %>&mediaId=<%= thread.getMediaId() %>&threadId=<%= thread.getThreadId() %>">
                    <h3><%= !visible ? "Spoiler-protected discussion" : escapeHtml(thread.getTitle()) %></h3>
                    <p class="discussion-muted">By <%= escapeHtml(thread.getCreatorUsername()) %></p>
                    <% if (!visible) { %>
					    <p class="discussion-spoiler">
					        Spoiler-protected discussion
					    </p>
					<% } else { %>
					    <p><%= escapeHtml(thread.getTopic()) %></p>
					<% } %>
                </a>
            <% }} %>

            <% if (canCreate && selectedMediaId != null) { %>
                <h2 style="margin-top:28px">Start one</h2>
                <form class="discussion-form" action="<%= ctx %>/discussions" method="post">
                    <input type="hidden" name="csrfToken" value="<%= escapeHtml(csrf) %>">
                    <input type="hidden" name="action" value="createThread">
                    <input type="hidden" name="groupId" value="<%= groupId %>">
                    <input type="hidden" name="mediaId" value="<%= selectedMediaId %>">
                    <label>Title</label>
                    <input name="title" maxlength="45" required>
                    <label>Topic</label>
                    <input name="topic" maxlength="45">
                    <label class="discussion-checkbox">
					    <input type="checkbox" name="isSpoiler" value="true">
					    Contains spoilers
					</label>
                    <label>Spoiler season</label>
                    <input type="number" name="spoilerSeason" min="0">
                    <label>Episode/chapter</label>
                    <input name="spoilerUnit" maxlength="45">
                    <button class="sp-btn" type="submit">Create discussion</button>
                </form>
            <% } else if (selectedMediaId == null) { %>
                <p class="discussion-muted">Open discussions from a shared media card to start a thread.</p>
            <% } %>
        </section>

        <section class="discussion-panel">
            <% if (selected == null) { %>
                <h2>Select a discussion</h2>
                <p class="discussion-muted">Choose a discussion from the left.</p>
            <% } else { %>
                <% if (selectedVisible) { %>
                    <h2><%= escapeHtml(selected.getTitle()) %></h2>
                    <p class="discussion-muted"><%= escapeHtml(selected.getTopic()) %></p>
                <% } else { %>
                    <h2>Spoiler-protected discussion</h2>
                    <p class="discussion-spoiler">Your progress has not reached this discussion's spoiler threshold.</p>
                <% } %>
                <% if (selected.getCreatorId() == currentUserId || canModerate) { %>
                    <form action="<%= ctx %>/discussions" method="post" onsubmit="return confirm('Delete this discussion and its messages?');">
                        <input type="hidden" name="csrfToken" value="<%= escapeHtml(csrf) %>">
                        <input type="hidden" name="action" value="deleteThread">
                        <input type="hidden" name="threadId" value="<%= selected.getThreadId() %>">
                        <button class="discussion-danger" type="submit">Delete discussion</button>
                    </form>
                <% } %>
                
                <% if (selectedVisible) { %>
                <% if (messages != null) { for (DiscussionMessage message : messages) {
                    boolean visible = visibleMessages != null && visibleMessages.contains(message.getMessageId());
                %>
                    <article class="discussion-message">
                        <strong><%= escapeHtml(message.getAuthorUsername()) %></strong>
                        <% if (message.isHidden()) { %>
                            <p class="discussion-muted">This message was hidden by a moderator.</p>
                        <% } else if (!visible) { %>
                            <details><summary class="discussion-spoiler">Reveal spoiler</summary><p><%= escapeHtml(message.getContent()) %></p></details>
                        <% } else { %>
                            <p><%= escapeHtml(message.getContent()) %></p>
                        <% } %>
                        <div class="discussion-actions">
                            <% if (message.getAuthorId() == currentUserId || canModerate) { %>
                                <form action="<%= ctx %>/discussions" method="post">
                                    <input type="hidden" name="csrfToken" value="<%= escapeHtml(csrf) %>">
                                    <input type="hidden" name="action" value="deleteMessage">
                                    <input type="hidden" name="messageId" value="<%= message.getMessageId() %>">
                                    <button class="discussion-danger" type="submit">Delete</button>
                                </form>
                            <% } %>
                            <% if (canModerate && !message.isHidden()) { %>
                                <form action="<%= ctx %>/discussions" method="post">
                                    <input type="hidden" name="csrfToken" value="<%= escapeHtml(csrf) %>">
                                    <input type="hidden" name="action" value="hideMessage">
                                    <input type="hidden" name="messageId" value="<%= message.getMessageId() %>">
                                    <button class="discussion-danger" type="submit">Hide</button>
                                </form>
                            <% } %>
                        </div>
                    </article>
                <% }} %>

                <form class="discussion-form" action="<%= ctx %>/discussions" method="post">
                    <input type="hidden" name="csrfToken" value="<%= escapeHtml(csrf) %>">
                    <input type="hidden" name="action" value="createMessage">
                    <input type="hidden" name="threadId" value="<%= selected.getThreadId() %>">
                    <label>Message</label>
                    <textarea name="content" maxlength="200" required></textarea>
                    <label>Spoiler season</label>
                    <input type="number" name="spoilerSeason" min="0">
                    <label>Episode/chapter</label>
                    <input name="spoilerUnit" maxlength="45">
                    <button class="sp-btn" type="submit">Post message</button>
                </form>
            <% } %>
            <% } %>
        </section>
    </div>
</main>
</body>
</html>
