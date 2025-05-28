<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Signup - Klotski</title>

    <meta name="viewport" content="width=device-width, initial-scale=1">
    <c:import url="/jsp/components/bootstrap.jsp"/>
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/index.css'/>">
</head>
<body class="background-color align-items-center position-relative">
<main class="main auth-main">
    <section class="klotski-form">

        <c:import url="/jsp/components/dark-mode-toggle.jsp"/>

        <header>
            <h1 class="klotski-form-title">Create an Account</h1>
        </header>

        <c:if test="${not empty errorMessage}">
            <aside class="klotski-auth-error" role="alert" aria-live="polite">
                <c:out value="${errorMessage}"/>
            </aside>
        </c:if>

        <aside class="klotski-auth-error" id="errorMessage" role="alert" aria-live="polite"></aside>

        <form class="d-flex flex-column gap-4" id="signupForm">
            <fieldset class="d-flex flex-column gap-2">
                <legend class="visually-hidden">Account Information</legend>

                <div class="klotski-input-container">
                    <label class="text-primary" for="name">Name:</label>
                    <input class="klotski-form-input"
                           type="text"
                           id="name"
                           name="name"
                           required
                           autocomplete="name"
                           aria-describedby="name-help" />
                </div>

                <div class="klotski-input-container">
                    <label class="text-primary" for="email">Email:</label>
                    <input class="klotski-form-input"
                           type="email"
                           id="email"
                           name="email"
                           required
                           autocomplete="email"
                           aria-describedby="email-help" />
                </div>

                <div class="klotski-input-container">
                    <label class="text-primary" for="password">Password:</label>
                    <input class="klotski-form-input"
                           type="password"
                           id="password"
                           name="password"
                           required
                           autocomplete="new-password"
                           aria-describedby="password-help" />
                </div>
            </fieldset>

            <button type="submit" class="btn btn-outline-primary">Register</button>
        </form>

        <footer>
            <p class="text-primary">
                Already have an account?
                <a class="text-secondary" href="<c:url value='/login'/>">Log in here</a>
            </p>
        </footer>
    </section>
</main>

<script>

    function getUserFriendlyMessage(serverResponse) {

        let message = 'Registration failed. Please try again.';

        try {
            const data = typeof serverResponse === 'string' ? JSON.parse(serverResponse) : serverResponse;

            const errorCode = data?.message?.['error-code'];
            const errorDetails = data?.message?.['error-details'];
            const serverMessage = data?.message?.message;

            switch (errorCode) {
                case 'EUR10':
                    message = 'This email address is already registered. Try logging in instead.';
                    break;
                case 'EUR05':
                    message = 'Please check your email format and password requirements.';
                    break;
                case 'EUR15':
                    message = 'We\'re having technical difficulties. Please try again later.';
                    break;
                case 'EUR20':
                    message = 'Invalid information provided. Please check your details.';
                    break;
                default:
                    if (errorDetails) {
                        message = errorDetails;
                    } else if (serverMessage) {
                        message = serverMessage;
                    }
                    break;
            }
        } catch (e) {
            console.error('Error parsing server response:', e);
            message = 'Unable to create account. Please check your information and try again.';
        }
        return message;
    }

    document.getElementById('signupForm').addEventListener('submit', function (e) {
        e.preventDefault();

        const name     = document.getElementById('name').value.trim();
        const email    = document.getElementById('email').value.trim();
        const password = document.getElementById('password').value;
        const errorDiv = document.getElementById('errorMessage');

        errorDiv.textContent = '';
        errorDiv.style.display = 'none';

        fetch('<%= request.getContextPath() %>/rest/auth/register', {
            method : 'POST',
            headers: { 'Content-Type': 'application/json' },
            body   : JSON.stringify({ name, email, password })
        })
            .then(async res => {
                if (!res.ok) {
                    const errorText = await res.text();
                    throw new Error(errorText);
                }
                return res.json();
            })
            .then(data => {
                localStorage.setItem('user', JSON.stringify(data.user));
                window.location.href = '<%= request.getContextPath() %>/home';
            })
            .catch(error => {
                errorDiv.textContent = getUserFriendlyMessage(error.message);
                errorDiv.style.display = 'block';
                errorDiv.focus();
            });
    });
</script>
</body>
</html>