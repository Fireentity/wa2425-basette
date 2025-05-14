<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Signup - Klotski</title>

    <link rel="stylesheet" type="text/css" href="<c:url value='/css/auth.css'/>">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <c:import url="/jsp/components/bootstrap.jsp"/>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.3/css/all.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
</head>
<body>
<div class="container">
    <h2>Create an account</h2>

    <c:if test="${not empty errorMessage}">
        <p class="error" style="display:block;"><c:out value="${errorMessage}"/></p>
    </c:if>

    <p class="error" id="errorMessage"></p>

    <form id="signupForm">
        <label for="name">Name:</label>
        <input  type="text"   id="name"     name="name"     required />

        <label for="email">Email:</label>
        <input  type="email"  id="email"    name="email"    required />

        <label for="password">Password:</label>
        <input  type="password" id="password" name="password" required />

        <button type="submit">Register</button>
    </form>

    <p class="redirect-link">
        Already have an account?
        <a href="<c:url value='/login'/>">Log in here</a>
    </p>
</div>

<!-- ──────────────────  INLINE SIGNUP JS  ────────────────── -->
<script>
    document.getElementById('signupForm').addEventListener('submit', function (e) {
        e.preventDefault();

        const name     = document.getElementById('name').value.trim();
        const email    = document.getElementById('email').value.trim();
        const password = document.getElementById('password').value;

        fetch('<%= request.getContextPath() %>/rest/auth/register', {
            method : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body   : JSON.stringify({ name, email, password })
        })
            .then(async res => {
                if (!res.ok) {
                    throw new Error(await res.text());
                }
                return res.json();
            })
            .then(data => {
                localStorage.setItem('user', JSON.stringify(data.user));
                alert('Registration successful! You are now logged in.');
                window.location.href = '<%= request.getContextPath() %>/home';
            })
            .catch(err => {
                const box = document.getElementById('errorMessage');
                box.textContent = err.message || 'Errore imprevisto.';
                box.style.display = 'block';
                console.error('Signup error:', err);
            });
    });
</script>
</body>
</html>
