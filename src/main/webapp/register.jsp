<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" session="false" %>
<% String ctx = request.getContextPath(); String error = (String)request.getAttribute("registerError"); %>
<!DOCTYPE html><html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Register — SamePage</title><link rel="stylesheet" href="<%=ctx%>/css/styles.css"></head>
<body class="sp-page"><header class="sp-header"><div class="sp-shell sp-nav"><a class="sp-brand" href="<%=ctx%>/index.jsp">SamePage.</a><nav class="sp-links"><a href="<%=ctx%>/media">Browse</a><a href="<%=ctx%>/login">Log In</a></nav></div></header>
<main class="sp-auth-layout"><section class="sp-auth-intro"><p class="sp-kicker">JOIN SAMEPAGE</p><h1>Your stories.<br><span>Your space.</span></h1><p>Create an account to build your library, track progress, and connect with groups.</p></section>
<section class="sp-auth-card"><div class="sp-auth-top"><div class="sp-brand-mark">S</div><h2>Create account</h2><p>All fields are required.</p></div>
<% if(error != null){ %><div class="sp-alert" role="alert"><%=error.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")%></div><% } %>
<form action="<%=ctx%>/register" method="post" class="sp-login-form">
<label for="displayName">Display name</label><input id="displayName" name="displayName" maxlength="45" required autocomplete="name">
<label for="username">Username</label><input id="username" name="username" maxlength="45" pattern="[A-Za-z0-9_.-]{3,45}" required autocomplete="username">
<label for="email">Email</label><input id="email" name="email" type="email" maxlength="45" required autocomplete="email">
<label for="password">Password (at least 8 characters)</label><input id="password" name="password" type="password" minlength="8" maxlength="1024" required autocomplete="new-password">
<label for="confirmPassword">Confirm password</label><input id="confirmPassword" name="confirmPassword" type="password" minlength="8" maxlength="1024" required autocomplete="new-password">
<button class="sp-btn sp-login-submit" type="submit">Create account</button></form></section></main></body></html>
