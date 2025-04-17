<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:useBean id="board" type="it.unipd.dei.webapp.resource.entities.Board" scope="request"/>
<jsp:useBean id="match" type="it.unipd.dei.webapp.resource.entities.Match" scope="request"/>
<jsp:useBean id="tiles" type="java.util.List" scope="request"/>
<c:set var="cellSize" value="50"/>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Klotski – Gioco</title>
    <style>
        .board {
            display: grid;
            grid-gap: 1px;
            border: 2px solid #000;
            margin: 20px auto;
            background-color: #000; /* evidenzia i gap */
        }

        .board div {
            background-color: #fff;
        }

        .exit-cell {
            opacity: 50%;
            background-color: red;
            z-index: 0;
        }

        .tile {
            background-color: #ccc;
            text-align: center;
            line-height: 50px;
            font-weight: bold;
            border: 1px solid #333;
            position: relative; /* per posizionare in modo assoluto le frecce se necessario */
            z-index: 1;
        }

        .tile.winning {
            background-color: #aaffaa;
        }

        .controls {
            text-align: center;
            margin-top: 20px;
        }

        .topButton {
            margin-right: auto;
            margin-left: auto;
            top: 0;
            left: 0;
            right: 0;
            width: fit-content;
            position: absolute;
        }

        .downButton {
            margin-right: auto;
            margin-left: auto;
            bottom: 0;
            left: 0;
            right: 0;
            width: fit-content;
            position: absolute;
        }

        .rightButton {
            margin-top: auto;
            margin-bottom: auto;
            right: 0;
            top: 0;
            bottom: 0;
            height: fit-content;
            position: absolute;
        }

        .leftButton {
            margin-top: auto;
            margin-bottom: auto;
            left: 0;
            top: 0;
            bottom: 0;
            height: fit-content;
            position: absolute;
        }
    </style>
</head>

<body>
<h1>Klotski</h1>

<!-- board/grid -------------------------------------------------------->
<div class="board"
     style="
             width : ${board.width  * cellSize}px;
             height: ${board.height * cellSize}px;
             grid-template-columns: repeat(${board.width},  ${cellSize}px);
             grid-template-rows   : repeat(${board.height}, ${cellSize}px);">

    <!-- tiles -->
    <c:forEach items="${tiles}" var="tile">
        <div class="tile ${tile.winning ? 'winning' : ''}"
             data-tile="${tile.id}"
             style="
                     grid-column: ${tile.x + 1} / span ${tile.width};
                     grid-row   : ${tile.y + 1} / span ${tile.height};">
            <span>${tile.id}</span>

            <button class="move topButton" data-dir="DOWN">&uarr;</button>
            <button class="move rightButton" data-dir="RIGHT">&rarr;</button>
            <button class="move downButton" data-dir="UP">&darr;</button>
            <button class="move leftButton" data-dir="LEFT">&larr;</button>
        </div>
    </c:forEach>

    <div class="exit-cell"
         style="
                 grid-column: ${board.exitX + 1};
                 grid-row   : ${board.exitY + 1};
                 background-color: red; opacity: .5;">
    </div>
</div>

<div class="controls">
    <button id="undoBtn"
            data-url="<c:url value='/rest/protected/match/${match.id}/undo'/>">
        Undo
    </button>
    <button id="resetBtn"
            data-url="<c:url value='/rest/protected/match/${match.id}/reset'/>">
        Reset
    </button>
</div>

<script>
    /**
     * Richiesta POST JSON (body opzionale)
     */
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
        if (!e.target.classList.contains('move')) return;
        e.preventDefault();

        const tileId = e.target.closest('.tile').dataset.tile;
        const direction = e.target.dataset.dir;
        const url = `<c:url value='/rest/protected/match/${match.id}'/>/tile/\${tileId}/move`;

        postJson(url, {direction})
            .then(() => location.reload())
            .catch(err => console.error(err));
    });
</script>
</body>
</html>
