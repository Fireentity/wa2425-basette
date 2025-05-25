<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Login - Klotski</title>

    <link rel="stylesheet" type="text/css" href="<c:url value='/css/index.css'/>">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <c:import url="/jsp/components/bootstrap.jsp"/>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.3/css/all.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
</head>
<body class="background-color align-items-center position-relative">
<main class="main auth-main">
    <div class="control">

        <c:import url="/jsp/components/dark-mode-toggle.jsp"/>

        <h2 class="form-title ">Login</h2>

        <c:if test="${not empty errorMessage}">
            <p class="error" style="display:block;"><c:out value="${errorMessage}"/></p>
        </c:if>

        <p class="error" id="errorMessage"></p>

        <form class="form-container" id="loginForm">
            <div class="input-container">
                <label class="text-color-dark" for="email">Email:</label>
                <input class="form-input"  type="email" id="email" name="email" required />
            </div>

            <div class="input-container">
                <label class="text-color-dark" for="password">Password:</label>
                <input class="form-input"  type="password" id="password" name="password" required />
            </div>

            <button class="control control-btn" type="submit">Login</button>
        </form>

        <p class="auth-redirect-text">
            Don’t have an account?
            <a class="control-link" href="<c:url value='/register'/>">Sign up here</a>
        </p>
    </div>
</main>


<!-- ─────────────────────  INLINE JS  ────────────────────── -->
<script>
    document.getElementById('loginForm').addEventListener('submit', function (e) {
        e.preventDefault();

        // collect values
        const email    = document.getElementById('email').value.trim();
        const password = document.getElementById('password').value;

        // POST JSON to the REST endpoint
        fetch('<%= request.getContextPath() %>/rest/auth/login', {
            method : 'POST',
            headers: {'Content-Type': 'application/json'},
            body   : JSON.stringify({ email, password })
        })
            .then(async res => {
                if (!res.ok) {
                    throw new Error(await res.text());
                }
                return res.json();
            })
            .then(() => {
                window.location.href = '<%= request.getContextPath() %>/home';
            })
            .catch(err => {
                const box = document.getElementById('errorMessage');
                box.textContent = err.message || 'Errore imprevisto.';
                box.style.display = 'block';
                console.error(err);
            });
    });
</script>
</body>
</html>
