<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<nav class="control navbar navbar-expand-lg mb-4" id="navbar">
    <div class="container-fluid">
        <a class="navbar-brand text-color" href="<c:url value='/home'/>">
            KLOTSKI
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarContent"
                aria-controls="navbarContent" aria-expanded="false" aria-label="Toggle navigation">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarContent">
            <ul class="navbar-nav ms-auto gap-3">
                <li class="nav-item d-flex align-items-center">
                    <a class="control-nav" href="<c:url value='/home'/>">Home</a>
                </li>
                <li class="nav-item d-flex align-items-center">
                    <a  class="control-nav" data-bs-toggle="modal" data-bs-target="#rulesModal">
                        Rules
                    </a>
                    <c:import url="/jsp/components/rules.jsp"/>
                </li>
                <li class="nav-item d-flex align-items-center">
                    <c:choose>
                        <c:when test="${not empty sessionScope.user}">
                            <a class="control-nav" href="<c:url value='/logout'/>">Logout</a>
                        </c:when>

                        <c:otherwise>
                            <a class="control-nav" href="<c:url value='/login'/>">Login</a>
                        </c:otherwise>
                    </c:choose>
                </li>
                <li class="nav-item d-flex align-items-center">
                    <button class="btn btn-sm text-highlight-color" onclick="toggleDarkMode()" title="Toggle Dark Mode">
                        <i id="darkModeIcon" class="fas fa-moon"></i>
                    </button>
                </li>
            </ul>

        </div>
    </div>
</nav>

<script>
    function toggleDarkMode() {
        const body = document.body;
        const icon = document.getElementById('darkModeIcon');

        body.classList.toggle('dark-mode');

        if (body.classList.contains('dark-mode')) {
            icon.classList.remove('fa-moon');
            icon.classList.add('fa-sun');
        } else {
            icon.classList.remove('fa-sun');
            icon.classList.add('fa-moon');
        }
    }

    window.addEventListener('DOMContentLoaded', () => {
        const icon = document.getElementById('darkModeIcon');
        if (document.body.classList.contains('dark-mode')) {
            icon.classList.remove('fa-moon');
            icon.classList.add('fa-sun');
        }
    });
</script>