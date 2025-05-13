<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<nav class="control navbar navbar-expand-lg mb-4" id="navbar">
    <div class="container-fluid">
        <a class="navbar-brand" href="<c:url value='/'/>">
            KLOTSKI
        </a>
        <!-- Centered Title -->
        <span class="navbar-text mx-auto">

        </span>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarContent"
                aria-controls="navbarContent" aria-expanded="false" aria-label="Toggle navigation">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarContent">
            <ul class="navbar-nav ms-auto">
                <li class="nav-item">
                    <a class="nav-link" href="<c:url value='/html/login.html'/>">Login</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="<c:url value='/logout'/>">Logout</a>
                </li>
            </ul>
            <button class="btn btn-sm highlight-color text-white" onclick="toggleDarkMode()">Toggle Dark Mode</button>
        </div>
    </div>
</nav>

<script>
    function toggleDarkMode() {
        document.body.classList.toggle('dark-mode');
    }
</script>