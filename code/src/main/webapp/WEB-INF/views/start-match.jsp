<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:useBean id="boardsConfig" type="it.unipd.dei.webapp.resource.config.BoardMapConfig" scope="request"/>
<jsp:useBean id="defaultBoard" type="it.unipd.dei.webapp.resource.config.BoardConfig" scope="request"/>
<c:set var="cellSize" value="50"/>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Klotski – New Game - ${defaultBoard.tiles}</title>
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/index.css'/>">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <c:import url="/jsp/components/bootstrap.jsp"/>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.3/css/all.min.css">
</head>
<!DOCTYPE html>
<body class="background-color align-items-center position-relative">

<section class="nav-container">
    <c:import url="/jsp/components/navbar.jsp"/>
</section>

<main class="main">
    <div class="game-select-container">
        <form action="<c:url value='/game/start'/>" method="get" class="d-flex flex-column align-items-center">
            <label for="boardSelect" class="text-color-dark">Select a Configuration:</label>
            <div class="select-container">
                <select id="boardSelect"
                        name="configId"
                        class="control-select"
                        onchange="this.form.submit()">
                    <c:forEach items="${boardsConfig.configurationNames}"
                               var="cfg">
                        <option value="${cfg}"
                                <c:if test="${cfg == selectedConfig}">
                                    selected="selected"
                                </c:if>
                        >${cfg}</option>
                    </c:forEach>
                </select>
                <i class="fas fa-caret-down select-arrow-icon"></i>
            </div>
        </form>
        <button  id="startBtn" class="control control-btn">Go!</button>
    </div>


    <div class="board" style="
            aspect-ratio: ${defaultBoard.width} / ${defaultBoard.height};
            grid-template-columns: repeat(${defaultBoard.width}, 1fr);
            grid-template-rows   : repeat(${defaultBoard.height}, 1fr);
            ">
        <c:forEach items="${defaultBoard.tiles}" var="tile">
            <div class="tile ${tile.winning ? 'winning' : ''}"
                 style="
                         grid-column: ${tile.x + 1} / span ${tile.width};
                         grid-row   : ${tile.y + 1} / span ${tile.height};
                         "></div>
        </c:forEach>

<%--        or i can simply remove the exit form this view--%>
        <div class="exit-cell"
             style="
                     grid-column: ${defaultBoard.exitX + 1} / span 2;
                     grid-row   : ${defaultBoard.height};">
        </div>
    </div>
</main>

    <script>
        // Avvia la partita via POST (rest/protected/match) e poi naviga su /game/play
        document.getElementById('startBtn')
            .addEventListener('click', () => {
                const cfg = document.getElementById('boardSelect').value;
                fetch('<c:url value="/rest/protected/match"/>', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/json'},
                    body: JSON.stringify({configuration: cfg})
                })
                    .then(r => {
                        if (!r.ok) throw new Error(r.statusText);
                        window.location.href = '<c:url value="/game/play"/>';
                    })
                    .catch(console.error);
            });
    </script>
</body>
</html>
