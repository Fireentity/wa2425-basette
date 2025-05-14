<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Login - Klotski</title>

    <!-- your stylesheet -->
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/auth.css'/>">

    <!-- keep anything else you already import -->
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <c:import url="/jsp/components/bootstrap.jsp"/>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.3/css/all.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
</head>
<body>
<div class="container">
    <h2>Member Login</h2>

    <c:if test="${not empty errorMessage}">
        <p class="error" style="display:block;"><c:out value="${errorMessage}"/></p>
    </c:if>

    <p class="error" id="errorMessage"></p>

    <form id="loginForm">
        <label for="email">Email:</label>
        <input  type="email" id="email" name="email" required />

        <label for="password">Password:</label>
        <input  type="password" id="password" name="password" required />

        <button type="submit">Login</button>
    </form>

    <p class="redirect-link">
        Don’t have an account?
        <a href="<c:url value='/register'/>">Sign up here</a>
    </p>
</div>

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
                    // try to extract plain-text error from the backend
                    throw new Error(await res.text());
                }
                return res.json();          // <- use the payload if you need it
            })
            .then(() => {
                // success – go to the game start page
                window.location.href = '<%= request.getContextPath() %>/game/start';
            })
            .catch(err => {
                // show error to the user
                const box = document.getElementById('errorMessage');
                box.textContent = err.message || 'Errore imprevisto.';
                box.style.display = 'block';
                console.error(err);
            });
    });
</script>
</body>
</html>
