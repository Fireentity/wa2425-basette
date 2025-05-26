<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<nav class="navbar navbar-expand-lg" id="navbar">
    <div class="container-fluid">
        <a class="navbar-brand" href="<c:url value='/home'/>">
            KLOTSKI
        </a>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarContent"
                aria-controls="navbarContent" aria-expanded="false" aria-label="Toggle navigation">
            <span class="text-primary fa fa-bars text-color"></span>
        </button>
        <div class="collapse navbar-collapse" id="navbarContent">
            <ul class="navbar-nav ms-auto gap-3">
                <li class="nav-item d-flex align-items-center">
                    <a class="text-primary klotski-nav-element" href="<c:url value='/home'/>">Home</a>
                </li>
                <li class="nav-item d-flex align-items-center">
                    <a class="text-primary klotski-nav-element" href="" data-bs-toggle="modal" data-bs-target="#rulesModal">
                        Rules
                    </a>
                    <c:import url="/jsp/components/rules.jsp"/>
                </li>
                <li class="nav-item d-flex align-items-center">
                    <c:choose>
                        <c:when test="${not empty sessionScope.user}">
                            <a class="text-primary klotski-nav-element" href="<c:url value='/logout'/>">Logout</a>
                        </c:when>

                        <c:otherwise>
                            <a class="text-primary klotski-nav-element" href="<c:url value='/login'/>">Login</a>
                        </c:otherwise>
                    </c:choose>
                </li>
                <li class="nav-item d-flex align-items-center">
                    <c:import url="/jsp/components/dark-mode-toggle.jsp"/>
                </li>
            </ul>

        </div>
    </div>
</nav>
