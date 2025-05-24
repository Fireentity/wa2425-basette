<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Home - Klotski</title>

    <link rel="stylesheet" type="text/css" href="<c:url value='/css/home.css'/>">
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/game.css'/>">


    <!-- anything else already imported -->
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <c:import url="/jsp/components/bootstrap.jsp"/>
    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css"
          integrity="sha512-…" crossorigin="anonymous" referrerpolicy="no-referrer"/>
</head>

<body class="background-color align-items-center position-relative">

<section class="nav-container">
    <c:import url="/jsp/components/navbar.jsp"/>
</section>




<!-- ====== NEW HOME-PAGE CONTENT (straight from your HTML) ====== -->
<main class="home-container">

    <div class="home-left">
        <h1>Welcome to Klotski!</h1>

        <c:if test="${not empty sessionScope.user}">
            <p>Hello, ${sessionScope.user.email()}!</p>
        </c:if>

        <c:if test="${empty sessionScope.user}">
            <p>Please
                <a href="<c:url value='/login'/>" class="login-link">log in</a>
                to continue.</p>
        </c:if>

        <!-- Game Introduction -->
        <div id="game-introduction">
            <h3 class="text-color" style="font-weight: bold">What is Klotski?</h3>
            <p>Step into the challenge of Klotski — a clever sliding puzzle that will test your logic, patience,
                and strategy as you guide the special block to freedom!</p>
            <p>Klotski is a sliding block puzzle where rectangular blocks of different sizes are arranged within a
                4 × 5 grid. Among these blocks, one is special (usually the largest), and your objective is to slide
                it into the designated goal area at the bottom of the board.</p>
            <p>You can only move the blocks horizontally or vertically. Lifting or rotating is not allowed. Solve
                the puzzle with the fewest moves and in the shortest possible time.</p>
            <br>
            <h3 class="text-color" style="font-weight: bold">Game Features</h3>
            <ul class="controls-list">
                <li><i class="fa-solid fa-arrows-rotate icon"></i>
                    <strong>Reset:</strong> Resets the board to its original state. All previous moves will be lost.
                </li>
                <li><i class="fas fa-undo icon"></i>
                    <strong>Undo:</strong> Reverts your last move. You can undo multiple steps unless you've reset.
                </li>
            </ul>
        </div>

        <!-- Game History (hidden by default) -->
        <div id="game-history" style="display:none;">
            <h2>Your Game History</h2>
            <ul>
                <li>Game 1: <span>Completed in 20 moves</span></li>
                <li>Game 2: <span>Completed in 10 moves</span></li>
            </ul>
        </div>
    </div>

    <div class="home-right">
        <div class="right-content">
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <a class="play-button" href="<c:url value='/game/start'/>">Play Now</a>
                </c:when>

                <c:otherwise>
                    <a class="play-button" href="<c:url value='/login'/>">Play Now</a>
                </c:otherwise>
            </c:choose>

            <!-- Static preview grid -->
            <div class="klotski-grid">
                <div class="block red"></div>
                <div class="block small"></div>
                <div class="block small"></div>
                <div class="block tall"></div>
                <div class="block tall"></div>
                <div class="block small"></div>
                <div class="block small"></div>
                <div class="block wide"></div>
                <div class="block"></div>
            </div>
        </div>
    </div>
    <c:import url="/jsp/components/game-history.jsp"/>
</main>
<!-- ====== /NEW HOME-PAGE CONTENT ====== -->

<!-- Inject real login status for the JS to consume -->
<script>
    // Will be true or false depending on whether sessionScope.user exists
    window.isLoggedIn = ${not empty sessionScope.user};
    const isLoggedIn = typeof window.isLoggedIn === 'boolean' ? window.isLoggedIn : false;

</script>

</body>
</html>
