
<%@ page contentType="text/html; charset=UTF-8"
         pageEncoding="UTF-8"
         session="false" %>
<%@ page import="java.util.List" %>
<%@ page import="samepage.Media" %>
<%@ page import="jakarta.servlet.http.HttpSession" %>

<%!
    // Escape text before inserting it into HTML.
    private String escapeHtml(Object value) {
        if (value == null) return "";

        return String.valueOf(value)
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
%>

<%
    String ctx = request.getContextPath();

    List<Media> mediaList =
        (List<Media>) request.getAttribute("mediaList");
    List<String> genres =
        (List<String>) request.getAttribute("genres");

    String searchText = (String) request.getAttribute("searchText");
    String selectedType = (String) request.getAttribute("selectedType");
    String selectedGenre = (String) request.getAttribute("selectedGenre");
    String selectedCreator = (String) request.getAttribute("selectedCreator");
    String selectedSeries = (String) request.getAttribute("selectedSeries");
    String selectedYear = (String) request.getAttribute("selectedYear");

    HttpSession activeSession = request.getSession(false);

    boolean loggedIn =
        activeSession != null &&
        activeSession.getAttribute("user_id") instanceof Integer;
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Browse Media — SamePage</title>

    <!-- Reuse the homepage CSS -->
    <link rel="stylesheet"
          href="<%= ctx %>/css/styles.css">
    <link rel="stylesheet"
      href="<%= ctx %>/css/media-covers.css">

    <!-- Catalog-specific styling -->
    <style>
        .catalog-main {
            padding: 65px 0 100px;
            min-height: 80vh;
        }

        .catalog-heading {
            margin-bottom: 30px;
        }

        .catalog-heading h1 {
            font-size: clamp(32px, 4vw, 48px);
            letter-spacing: -1.5px;
            margin: 8px 0;
        }

        .catalog-heading p:not(.sp-kicker) {
            color: var(--muted);
        }

        .catalog-search {
            display: grid;
            grid-template-columns: repeat(3, minmax(180px, 1fr));
            align-items: end;
            gap: 16px;
            padding: 22px;
            max-width: 1050px;
            margin-bottom: 40px;
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 14px;
        }

        .search-field {
            display: flex;
            flex-direction: column;
            gap: 8px;
            min-width: 0;
        }

        .search-field label {
            color: var(--text);
            font-size: 13px;
            font-weight: 750;
        }

        .search-help {
            min-height: 34px;
            color: var(--muted);
            font-size: 12px;
            line-height: 1.4;
        }

        .catalog-search input,
        .catalog-search select {
            width: 100%;
            min-width: 0;
            min-height: 46px;
            padding: 12px 13px;
            background: #101a2b;
            color: var(--text);
            border: 1px solid var(--border);
            border-radius: 9px;
            outline: none;
        }

        .catalog-search input:focus,
        .catalog-search select:focus {
            border-color: var(--accent);
        }

        .catalog-search button {
            min-height: 46px;
            background: var(--accent);
            color: #091120;
            border: none;
            border-radius: 9px;
            padding: 12px 24px;
            font-weight: 750;
            cursor: pointer;
            white-space: nowrap;
        }

        .catalog-search button:hover {
            background: #acc2ff;
        }

        .search-actions {
            display: flex;
            align-items: center;
            gap: 12px;
            grid-column: 1 / -1;
        }

        .search-reset {
            color: var(--accent);
            font-size: 13px;
            font-weight: 700;
        }

        .catalog-results-heading {
            font-size: 20px;
            margin-bottom: 20px;
        }

        .media-container {
            display: grid;
            grid-template-columns:
                repeat(auto-fill, minmax(255px, 1fr));
            gap: 20px;
        }

        .media-card {
            display: flex;
            flex-direction: column;
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: 15px;
            padding: 24px;
            transition: transform 0.2s,
                        border-color 0.2s;
        }

        .media-card:hover {
            transform: translateY(-4px);
            border-color: #50638b;
        }

        .media-card h2 {
            color: var(--text);
            font-size: 21px;
            margin-bottom: 14px;
        }

        .media-card p {
            color: var(--muted);
            font-size: 13px;
            margin-bottom: 9px;
            line-height: 1.5;
        }

        .media-card strong {
            color: #dae3f5;
        }

        .media-type {
            display: inline-block;
            align-self: flex-start;
            padding: 5px 10px;
            background: #263553;
            color: var(--accent);
            border-radius: 6px;
            font-size: 11px;
            font-weight: 800;
            text-transform: uppercase;
            letter-spacing: 1px;
            margin-bottom: 16px;
        }

        .media-description {
            flex: 1;
            padding-top: 10px;
        }

        .add-button {
            background: var(--accent);
            color: #091120;
            border: none;
            border-radius: 9px;
            padding: 12px 16px;
            font-weight: 700;
            cursor: pointer;
            margin-top: 18px;
            width: 100%;
        }

        .add-button:hover {
            background: #acc2ff;
        }

        .login-to-add {
            display: block;
            text-align: center;
            background: transparent;
            color: var(--accent) !important;
            border: 1px solid var(--accent);
            border-radius: 9px;
            padding: 11px;
            font-size: 13px;
            font-weight: 700;
            margin-top: 18px;
        }

        .empty-results {
            color: var(--muted);
            background: var(--surface);
            border: 1px solid var(--border);
            padding: 30px;
            border-radius: 12px;
        }

        @media (max-width: 850px) {
            .catalog-search {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }
            .search-actions {
                grid-column: 1 / -1;
            }
        }

        @media (max-width: 600px) {
            .catalog-search {
                grid-template-columns: 1fr;
                padding: 17px;
            }
            .search-help {
                min-height: 0;
            }
            .search-actions {
                grid-column: auto;
                align-items: stretch;
                flex-direction: column;
            }
        }
    </style>
</head>

<body class="sp-page">

    <!-- SAMEPAGE NAVIGATION -->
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
				<a href="<%= ctx %>/index.jsp#featured">Featured</a>
				<a href="<%= ctx %>/groups">Groups</a>
                <% if (loggedIn) { %><a href="<%= ctx %>/friends">Friends</a><% } %>
            </nav>

            <div class="sp-account">

                <% if (loggedIn) { %>

                    <a class="sp-btn sp-btn-outline" href="<%= ctx %>/my-list">My List</a>
                    <a class="sp-login-link" href="<%= ctx %>/profile">Profile</a>
                    <% if (activeSession != null && "admin".equalsIgnoreCase(String.valueOf(activeSession.getAttribute("role")))) { %>
                        <a class="sp-login-link" href="<%= ctx %>/admin">Admin</a>
                    <% } %>

                    <form action="<%= ctx %>/logout"
                          method="post">
                        <button class="sp-btn sp-btn-small"
                                type="submit">
                            Log Out
                        </button>
                    </form>

                <% } else { %>

                    <a class="sp-login-link" href="<%= ctx %>/login">Log In</a>

                    <a class="sp-btn sp-btn-small"
                       href="<%= ctx %>/login">
                        Get Started
                    </a>

                <% } %>

            </div>
        </div>
    </header>

    <!-- CATALOG -->
    <main class="catalog-main">
        <div class="sp-shell">

            <div class="catalog-heading">
                <p class="sp-kicker">DISCOVER MEDIA</p>

                <h1>Explore the catalog.</h1>

                <p>
                    Find your next favorite story.
                    Search shows, anime, films, and books.
                </p>
            </div>

            <!-- SEARCH -->
            <form class="catalog-search"
                  method="get"
                  action="<%= ctx %>/media">

                <div class="search-field">
                    <label for="media-query">Title</label>
                    <input id="media-query"
                           type="search"
                           name="q"
                           value="<%= escapeHtml(searchText) %>"
                           placeholder="e.g. Dune, Interstellar, Arcane"
                           aria-describedby="title-help">
                    <span class="search-help" id="title-help">
                        Enter all or part of the title. Leave blank to browse everything.
                    </span>
                </div>

                <div class="search-field">
                    <label for="media-type">Media category</label>
                    <select id="media-type" name="type" aria-describedby="type-help">
                        <option value="">All categories</option>
                        <option value="tv_show" <%= "tv_show".equals(selectedType) ? "selected" : "" %>>TV shows</option>
                        <option value="movie" <%= "movie".equals(selectedType) ? "selected" : "" %>>Movies</option>
                        <option value="animated_show" <%= "animated_show".equals(selectedType) ? "selected" : "" %>>Animated shows</option>
                        <option value="book" <%= "book".equals(selectedType) ? "selected" : "" %>>Books</option>
                    </select>
                    <span class="search-help" id="type-help">
                        Choose the kind of media you want to see.
                    </span>
                </div>

                <div class="search-field">
                    <label for="media-creator">Author / Creator</label>
                    <input id="media-creator"
                           type="search"
                           name="creator"
                           value="<%= escapeHtml(selectedCreator) %>"
                           placeholder="e.g. Frank Herbert">
                    <span class="search-help">
                        Find media by its listed author or creator.
                    </span>
                </div>

                <div class="search-field">
                    <label for="media-series">Series</label>
                    <input id="media-series"
                           type="search"
                           name="series"
                           value="<%= escapeHtml(selectedSeries) %>"
                           placeholder="e.g. Dune">
                    <span class="search-help">
                        Search by a series or franchise name.
                    </span>
                </div>

                <div class="search-field">
                    <label for="media-year">Release year</label>
                    <input id="media-year"
                           type="search"
                           name="year"
                           value="<%= escapeHtml(selectedYear) %>"
                           placeholder="e.g. 2021">
                    <span class="search-help">
                        Enter a full year or part of a year.
                    </span>
                </div>

                <div class="search-field">
                    <label for="media-genre">Genre</label>
                    <select id="media-genre" name="genre">
                        <option value="">All genres</option>
                        <% if (genres != null) {
                            for (String genreOption : genres) { %>
                                <option value="<%= escapeHtml(genreOption) %>"
                                    <%= genreOption.equals(selectedGenre) ? "selected" : "" %>>
                                    <%= escapeHtml(genreOption) %>
                                </option>
                        <%  }
                           } %>
                    </select>
                    <span class="search-help">
                        Narrow results by genre, or leave as “All genres”.
                    </span>
                </div>

                <div class="search-actions">
                    <button type="submit">Search catalog</button>
                    <a class="search-reset" href="<%= ctx %>/media">Clear filters</a>
                </div>
            </form>

            <script>
                (function () {
                    const typeSelect = document.getElementById("media-type");
                    const titleInput = document.getElementById("media-query");
                    const titleHelp = document.getElementById("title-help");

                    const titleGuidance = {
                        tv_show: {
                            placeholder: "e.g. The Queen's Gambit",
                            help: "Enter the name of the TV show."
                        },
                        movie: {
                            placeholder: "e.g. Interstellar",
                            help: "Enter the name of the movie."
                        },
                        animated_show: {
                            placeholder: "e.g. Arcane or Frieren",
                            help: "Enter the name of the animated show or anime."
                        },
                        book: {
                            placeholder: "e.g. Dune or The Hobbit",
                            help: "Enter the book's title."
                        },
                        "": {
                            placeholder: "e.g. Dune, Interstellar, Arcane",
                            help: "Enter all or part of the title. Leave blank to browse everything."
                        }
                    };

                    function updateTitleGuidance() {
                        const guidance = titleGuidance[typeSelect.value] || titleGuidance[""];
                        titleInput.placeholder = guidance.placeholder;
                        titleHelp.textContent = guidance.help;
                    }

                    typeSelect.addEventListener("change", updateTitleGuidance);
                    updateTitleGuidance();
                })();
            </script>

            <% if (request.getAttribute("searchError") != null) { %>
                <div class="sp-alert" role="alert"><%= escapeHtml(request.getAttribute("searchError")) %></div>
            <% } %>
            
            <p class="sp-cover-credits">
			    <a href="<%= ctx %>/cover-credits.html">
			        Artwork sources and credits
			    </a>
			</p>
			
            <h2 class="catalog-results-heading">
                <%= (searchText != null && !searchText.isBlank())
                    || (selectedCreator != null && !selectedCreator.isBlank())
                    || (selectedSeries != null && !selectedSeries.isBlank())
                    || (selectedYear != null && !selectedYear.isBlank())
                    || (selectedType != null && !selectedType.isBlank())
                    || (selectedGenre != null && !selectedGenre.isBlank())
                    ? "Search Results" : "Browse All Media" %>
            </h2>

            <!-- DATABASE RESULTS -->
            <div class="media-container">

                <%
                    if (mediaList != null &&
                        !mediaList.isEmpty()) {

                        for (Media media : mediaList) {
                %>

                    <article class="media-card">
                    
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

                        <span class="media-type">
                            <%= escapeHtml(
                                media.getMediaType()) %>
                        </span>

                        <h2>
                            <%= escapeHtml(
                                media.getTitle()) %>
                        </h2>

                        <p>
                            <strong>Creator:</strong>
                            <%= escapeHtml(
                                media.getCreator()) %>
                        </p>

                        <p>
                            <strong>Genre:</strong>
                            <%= escapeHtml(media.getGenre()) %>
                        </p>

                        <p>
                            <strong>Release Year:</strong>
                            <%= escapeHtml(
                                media.getReleaseYear()) %>
                        </p>

                        <p>
                            <strong>Total Seasons:</strong>
                            <%= media.getTotalSeasons() %>
                        </p>

                        <p class="media-description">
                            <%= escapeHtml(
                                media.getDescription()) %>
                        </p>

                        <% if (loggedIn) { %>

                            <form method="post"
                                  action="<%= ctx %>/tracks/add">

                                <input
                                    type="hidden"
                                    name="mediaId"
                                    value="<%= media.getMediaId() %>">

                                <button class="add-button"
                                        type="submit">
                                    + Add to My List
                                </button>
                            </form>

                        <% } else { %>

                            <a class="login-to-add"
                               href="<%= ctx %>/login">
                                Log In to Add
                            </a>

                        <% } %>

                    </article>

                <%
                        }
                    }
                %>

            </div>

            <% if (mediaList == null ||
                   mediaList.isEmpty()) { %>

                <div class="empty-results">
                    No media found. Try another search.
                </div>

            <% } %>

        </div>
    </main>

    <!-- FOOTER -->
    <footer class="sp-footer">
        <div class="sp-shell sp-footer-inner">

            <span class="sp-brand">SamePage.</span>

            <span>
                © 2026 SamePage · CS157A Team 7
            </span>

        </div>
    </footer>
    <script src="<%= ctx %>/js/scroll-restore.js"></script>
</body>
</html>
