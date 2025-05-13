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
    <title>Klotski – game</title>

    <link rel="stylesheet" type="text/css" href="<c:url value='/css/game.css'/>">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <c:import url="/jsp/components/bootstrap.jsp"/>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.3/css/all.min.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/4.7.0/css/font-awesome.min.css">
</head>

<body class="background-color d-flex flex-column justify-content-center align-items-center vh-100 position-relative p-5">

    <c:import url="/jsp/components/navbar.jsp"/>

    <h1 class="mb-4 text-center text-color">Klotski</h1>

    <!-- board/grid -------------------------------------------------------->
    <div class="board mb-4"
         style="
                 aspect-ratio: ${board.width} / ${board.height};
                 grid-template-columns: repeat(${board.width}, 1fr);
                 grid-template-rows   : repeat(${board.height}, 1fr);">

        <!-- tiles -->
        <c:forEach items="${tiles}" var="tile">
            <div class="tile ${tile.winning ? 'winning' : ''}"
                 data-tile="${tile.id}"
                 style="
                         grid-column: ${tile.x + 1} / span ${tile.width};
                         grid-row   : ${tile.y + 1} / span ${tile.height};">

                <!-- movement arrows -->
                <button class="arrow top-arrow"    data-dir="DOWN"  ><i class="fas fa-caret-up"></i></button>
                <button class="arrow right-arrow"  data-dir="RIGHT" ><i class="fas fa-caret-right"></i></button>
                <button class="arrow down-arrow"   data-dir="UP"    ><i class="fas fa-caret-down"></i></button>
                <button class="arrow left-arrow"   data-dir="LEFT"  ><i class="fas fa-caret-left"></i></button>
            </div>
        </c:forEach>

        <div class="exit-cell"
             style="
                     grid-column: ${board.exitX + 1} / span 2;
                     grid-row   : ${board.height};">
        </div>
    </div>

    <div class="controls mb-2">
        <button id="undoBtn"
                class="control control-btn m-2"
                data-url="<c:url value='/rest/protected/match/${match.id}/undo'/>">
            Undo
        </button>
        <button id="resetBtn"
                class="control control-btn m-2"
                data-url="<c:url value='/rest/protected/match/${match.id}/reset'/>">
            Reset
        </button>
    </div>

    <script>
        const postJson = (url, body = {}) =>
            fetch(url, {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: Object.keys(body).length ? JSON.stringify(body) : null
            })
                .then(r => {
                    if (!r.ok) throw new Error(r.statusText);
                });

        document.querySelectorAll('#undoBtn, #resetBtn')
            .forEach(btn => btn.addEventListener('click', e => {
                e.preventDefault();
                postJson(btn.dataset.url).then(() => location.reload());
            }));

        document.querySelector('.board').addEventListener('click', e => {
            const button = e.target.closest('.arrow');
            if (!button) return;
            e.preventDefault();

            const tileId = button.closest('.tile').dataset.tile;
            const direction = button.dataset.dir;
            const url = `<c:url value='/rest/protected/match/${match.id}'/>/tile/\${tileId}/move`;

            postJson(url, {direction})
                .then(() => location.reload())
                .catch(err => console.error(err));
        });
    </script>
</body>
</html>
