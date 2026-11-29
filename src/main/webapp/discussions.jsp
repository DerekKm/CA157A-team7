<%@ page import="java.util.List" %>
<%@ page import="samepage.DiscussionThread" %>
<%@ page import="samepage.DiscussionMessage" %>

<%
    String ctx = request.getContextPath();

    Integer groupId =
        (Integer) request.getAttribute("groupId");

    List<DiscussionThread> threads =
        (List<DiscussionThread>)
        request.getAttribute("threads");

    DiscussionThread selectedThread =
        (DiscussionThread)
        request.getAttribute("selectedThread");

    List<DiscussionMessage> messages =
        (List<DiscussionMessage>)
        request.getAttribute("messages");
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Discussions - SamePage</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            max-width: 1000px;
            margin: 40px auto;
            padding: 20px;
            background-color: #f7f7f7;
        }

        h1, h2, h3 {
            color: #222;
        }

        .thread,
        .message,
        form {
            background-color: white;
            border: 1px solid #dddddd;
            padding: 15px;
            margin: 15px 0;
            border-radius: 8px;
        }

        .thread:hover {
            background-color: #f0f0f0;
        }

        input,
        textarea {
            display: block;
            width: 100%;
            box-sizing: border-box;
            margin: 8px 0;
            padding: 10px;
        }

        textarea {
            min-height: 100px;
        }

        button {
            padding: 9px 15px;
            cursor: pointer;
            border: none;
            border-radius: 5px;
            background-color: #222;
            color: white;
        }

        button:hover {
            background-color: #555;
        }

        a {
            color: #1558b0;
        }

        .spoiler {
            color: #a33;
        }

        .message-actions {
            display: flex;
            gap: 10px;
        }

        .message-actions form {
            padding: 0;
            margin: 0;
            border: none;
        }
    </style>
</head>

<body>

    <h1>Group Discussions</h1>

    <p>
        <a href="<%= ctx %>/groups?groupId=<%= groupId %>">
            Back to Group
        </a>
    </p>

    <h2>Create a Discussion</h2>

    <form action="<%= ctx %>/discussions" method="post">

        <input type="hidden"
               name="action"
               value="createThread">

        <input type="hidden"
               name="groupId"
               value="<%= groupId %>">

        <label>Media ID</label>
        <input type="number"
               name="mediaId"
               placeholder="Enter the media ID"
               required>

        <label>Discussion title</label>
        <input type="text"
               name="title"
               placeholder="Example: Season 1 theories"
               required>

        <label>Topic</label>
        <input type="text"
               name="topic"
               placeholder="What is this discussion about?">

        <label>
            <input type="checkbox"
                   name="isSpoiler"
                   value="true">
            This discussion contains spoilers
        </label>

        <label>Spoiler season</label>
        <input type="number"
               name="spoilerSeason"
               placeholder="Optional">

        <label>Spoiler episode or chapter</label>
        <input type="text"
               name="spoilerUnit"
               placeholder="Optional">

        <button type="submit">
            Create Discussion
        </button>
    </form>

    <h2>Existing Discussions</h2>

    <% if (threads == null || threads.isEmpty()) { %>

        <p>No discussions have been created yet.</p>

    <% } else { %>

        <% for (DiscussionThread thread : threads) { %>

            <div class="thread">

                <h3>
                    <a href="<%= ctx %>/discussions?groupId=<%= groupId %>&threadId=<%= thread.getThreadId() %>">
                        <%= thread.getTitle() %>
                    </a>
                </h3>

                <p>
                    Topic:
                    <%= thread.getTopic() %>
                </p>

                <p>
                    Created by:
                    <%= thread.getCreatorUsername() %>
                </p>

                <% if (thread.isSpoiler()) { %>

                    <p class="spoiler">
                        This discussion contains spoilers.
                        Season <%= thread.getSpoilerSeason() %>,
                        <%= thread.getSpoilerUnit() %>
                    </p>

                <% } %>

            </div>

        <% } %>

    <% } %>

    <% if (selectedThread != null) { %>

        <hr>

        <h2>
            <%= selectedThread.getTitle() %>
        </h2>

        <p>
            Topic:
            <%= selectedThread.getTopic() %>
        </p>

        <h3>Messages</h3>

        <% if (messages == null || messages.isEmpty()) { %>

            <p>No messages yet.</p>

        <% } else { %>

            <% for (DiscussionMessage message : messages) { %>

                <div class="message">

                    <strong>
                        <%= message.getAuthorUsername() %>
                    </strong>

                    <p>
                        <% if (message.isHidden()) { %>

                            This message was hidden by a moderator.

                        <% } else if (
                            message.getSpoilerSeason() != null ||
                            message.getSpoilerUnit() != null) { %>

                            <details>
                                <summary>
                                    Reveal spoiler
                                </summary>

                                <p>
                                    <%= message.getContent() %>
                                </p>
                            </details>

                        <% } else { %>

                            <%= message.getContent() %>

                        <% } %>
                    </p>

                    <div class="message-actions">

                        <form action="<%= ctx %>/discussions"
                              method="post">

                            <input type="hidden"
                                   name="action"
                                   value="deleteMessage">

                            <input type="hidden"
                                   name="messageId"
                                   value="<%= message.getMessageId() %>">

                            <input type="hidden"
                                   name="threadId"
                                   value="<%= selectedThread.getThreadId() %>">

                            <button type="submit">
                                Delete
                            </button>
                        </form>

                        <form action="<%= ctx %>/discussions"
                              method="post">

                            <input type="hidden"
                                   name="action"
                                   value="hideMessage">

                            <input type="hidden"
                                   name="messageId"
                                   value="<%= message.getMessageId() %>">

                            <input type="hidden"
                                   name="threadId"
                                   value="<%= selectedThread.getThreadId() %>">

                            <button type="submit">
                                Hide
                            </button>
                        </form>

                    </div>

                </div>

            <% } %>

        <% } %>

        <h3>Post a Message</h3>

        <form action="<%= ctx %>/discussions"
              method="post">

            <input type="hidden"
                   name="action"
                   value="createMessage">

            <input type="hidden"
                   name="threadId"
                   value="<%= selectedThread.getThreadId() %>">

            <textarea name="content"
                      placeholder="Write your message here"
                      required></textarea>

            <label>Spoiler season, if applicable</label>
            <input type="number"
                   name="spoilerSeason"
                   placeholder="Optional">

            <label>Spoiler episode or chapter, if applicable</label>
            <input type="text"
                   name="spoilerUnit"
                   placeholder="Optional">

            <button type="submit">
                Post Message
            </button>
        </form>

    <% } %>

</body>
</html>