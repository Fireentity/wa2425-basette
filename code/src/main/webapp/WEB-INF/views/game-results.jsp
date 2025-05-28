<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:useBean id="board" type="it.unipd.dei.webapp.resource.entities.Board" scope="request"/>
<jsp:useBean id="match" type="it.unipd.dei.webapp.resource.entities.Match" scope="request"/>
<jsp:useBean id="tiles" type="java.util.List" scope="request"/>
<c:set var="cellSize" value="50"/>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Game Results - Klotski</title>

    <meta name="viewport" content="width=device-width, initial-scale=1">
    <c:import url="/jsp/components/bootstrap.jsp"/>
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/index.css'/>">
</head>

<body class="background-color align-items-center position-relative">

<header class="klotski-nav-container">
    <c:import url="/jsp/components/navbar.jsp"/>
</header>

<main class="main d-flex flex-column align-items-center">
    <section class="text-center">

        <h1 class="display-4 text-success">
            <span class="celebration-stars">
                <i class="fas fa-star"></i>
            </span>
            Congratulations!
            <span class="celebration-stars">
                <i class="fas fa-star"></i>
            </span>
        </h1>

        <p class="lead text-primary">You have successfully completed the Klotski puzzle!</p>
    </section>

    <section class="klotski-board"
             style="
                     aspect-ratio: ${board.width} / ${board.height};
                     grid-template-columns: repeat(${board.width}, 1fr);
                     grid-template-rows   : repeat(${board.height}, 1fr);">

        <c:forEach items="${tiles}" var="tile">
            <div class="klotski-tile ${tile.winning ? 'winning' : ''}"
                 data-tile="${tile.id}"
                 style="grid-column: ${tile.x + 1} / span ${tile.width};grid-row   : ${tile.y + 1} / span ${tile.height};"
            >
            </div>
        </c:forEach>

        <div class="exit-cell"
             style="
                     grid-column: ${board.exitX + 1} / span 2;
                     grid-row   : ${board.height};">
        </div>
    </section>

    <a href="<c:url value='/home'/>" class="btn btn-outline-primary">
        <i class="fas fa-home me-2"></i>Back to Home
    </a>
</main>
</body>
</html>