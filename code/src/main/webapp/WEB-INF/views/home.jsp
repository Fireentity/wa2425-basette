<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Home - Klotski</title>
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <c:import url="/jsp/components/bootstrap.jsp"/>
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/index.css'/>">
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/home.css'/>">
</head>

<body class="background-color">

<header class="klotski-nav-container">
    <c:import url="/jsp/components/navbar.jsp"/>
</header>

<main class="main">
    <!-- Hero Section -->
    <section class="klotski-hero-section">
        <div class="container">
            <h1 class="display-4 mb-3">Welcome to Klotski!</h1>
            <c:if test="${not empty sessionScope.user}">
                <p class="lead text-primary">Hello, ${sessionScope.user.email()}!</p>
            </c:if>
            <c:if test="${empty sessionScope.user}">
                <p class="lead">Please
                    <a href="<c:url value='/login'/>" class="text-secondary">log in</a>
                    to start playing and track your progress.
                </p>
            </c:if>
        </div>
    </section>

    <!-- Action Buttons -->
    <section class="d-flex flex-row gap-2 mb-4">
        <c:choose>
            <c:when test="${not empty sessionScope.user}">
                <a class="btn btn-primary" href="<c:url value='/game/start'/>">
                    <i class="fas fa-play me-2"></i>Start New Game
                </a>
                <a class="btn btn-outline-primary" href="<c:url value='/game/play'/>">
                    <i class="fas fa-redo me-2"></i>Continue Playing
                </a>
            </c:when>
            <c:otherwise>
                <a class="btn btn-primary" href="<c:url value='/login'/>">
                    <i class="fas fa-play me-2"></i>Start Playing
                </a>
                <a class="btn btn-outline-primary" href="<c:url value='/register'/>">
                    <i class="fas fa-user-plus me-2"></i>Create Account
                </a>
            </c:otherwise>
        </c:choose>
    </section>

    <!-- Two Column Layout -->
    <div class="row g-4">
        <!-- Left Column: Game Introduction -->
        <div class="<c:choose>
            <c:when test="${empty sessionScope.user}">col-12</c:when>
            <c:otherwise>col-lg-6</c:otherwise>
            </c:choose>">
            <section class="klotski-game-introduction">
                <article class="card h-100">
                    <div class="text-primary p-4 d-flex flex-column">
                        <div class="flex-grow-1">
                            <h2 class="card-title text-primary">What is Klotski?</h2>
                            <p>
                                Step into the challenge of Klotski — a clever sliding puzzle that will test your
                                logic, patience, and strategy as you guide the special block to freedom!
                            </p>
                            <p>
                                Klotski is a sliding block puzzle where rectangular blocks of different sizes are
                                arranged within a 4 × 5 grid. Your objective is to slide the special block into
                                the designated goal area at the bottom of the board.
                            </p>
                            <ul class="list-unstyled">
                                <li><i class="fas fa-check text-success me-2"></i>Only horizontal or vertical
                                    movements allowed
                                </li>
                                <li><i class="fas fa-check text-success me-2"></i>Solve with the fewest moves
                                    possible
                                </li>
                                <li><i class="fas fa-check text-success me-2"></i>Multiple difficulty levels
                                    available
                                </li>
                            </ul>
                        </div>
                        <figure class="text-center mt-3">
                            <img src="<c:url value='/images/grid-preview.png'/>"
                                 alt="Klotski Game Preview"
                                 class="klotski-preview-image img-fluid">
                        </figure>
                    </div>
                </article>
            </section>
        </div>

        <!-- Right Column: Match History -->
        <c:if test="${not empty sessionScope.user}">
            <div class="col-lg-6">
                <c:import url="/jsp/components/game-history.jsp"/>
            </div>
        </c:if>
    </div>
</main>

</body>
</html>