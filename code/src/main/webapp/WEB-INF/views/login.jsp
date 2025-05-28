<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Login - Klotski</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <c:import url="/jsp/components/bootstrap.jsp"/>
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/index.css'/>">
</head>
<body class="background-color align-items-center position-relative">
<main class="main auth-main">
    <section class="klotski-form">

        <c:import url="/jsp/components/dark-mode-toggle.jsp"/>

        <header class="klotski-form-title">
            <h1 class="klotski-form-title">Login</h1>
        </header>

        <c:if test="${not empty errorMessage}">
            <aside class="klotski-auth-error" role="alert" aria-live="polite">
                <c:out value="${errorMessage}"/>
            </aside>
        </c:if>

        <aside class="klotski-auth-error" id="errorMessage" role="alert" aria-live="polite"></aside>

        <form class="d-flex flex-column gap-4" id="loginForm" data-context-path="<%= request.getContextPath() %>">
            <fieldset class="d-flex flex-column gap-2">
                <legend class="visually-hidden">Login Credentials</legend>

                <div class="klotski-input-container">
                    <label class="text-primary" for="email">Email:</label>
                    <input class="klotski-form-input"
                           type="email"
                           id="email"
                           name="email"
                           required
                           autocomplete="email"
                           aria-describedby="email-help"/>
                </div>

                <div class="klotski-input-container">
                    <label class="text-primary" for="password">Password:</label>
                    <input class="klotski-form-input"
                           type="password"
                           id="password"
                           name="password"
                           required
                           autocomplete="current-password"
                           aria-describedby="password-help"/>
                </div>
            </fieldset>

            <button type="submit" class="btn btn-outline-primary">Login</button>
        </form>

        <footer>
            <p class="text-primary">
                Don't have an account?
                <a class="text-secondary" href="<c:url value='/register'/>">Sign up here</a>
            </p>
        </footer>
    </section>
</main>
<script src="<c:url value='/js/login.js'/>"></script>
</body>
</html>