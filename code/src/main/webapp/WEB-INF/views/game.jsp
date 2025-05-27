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

    <meta name="viewport" content="width=device-width, initial-scale=1">
    <c:import url="/jsp/components/bootstrap.jsp"/>
    <link rel="stylesheet" type="text/css" href="<c:url value='/css/index.css'/>">
</head>

<body class="background-color align-items-center position-relative">

<section class="klotski-nav-container">
    <c:import url="/jsp/components/navbar.jsp"/>
</section>

<main class="main">
    <div class="klotski-board"
         style="
                 aspect-ratio: ${board.width} / ${board.height};
                 grid-template-columns: repeat(${board.width}, 1fr);
                 grid-template-rows   : repeat(${board.height}, 1fr);">

        <!-- tiles -->
        <c:forEach items="${tiles}" var="tile">
            <div class="klotski-tile ${tile.winning ? 'winning' : ''}"
                 data-tile="${tile.id}"
                 style="grid-column: ${tile.x + 1} / span ${tile.width};grid-row   : ${tile.y + 1} / span ${tile.height};"
            >

                <!-- movement arrows -->
                <button class="arrow top-arrow" data-dir="DOWN"><i class="fas fa-caret-up"></i></button>
                <button class="arrow right-arrow" data-dir="RIGHT"><i class="fas fa-caret-right"></i></button>
                <button class="arrow down-arrow" data-dir="UP"><i class="fas fa-caret-down"></i></button>
                <button class="arrow left-arrow" data-dir="LEFT"><i class="fas fa-caret-left"></i></button>
            </div>
        </c:forEach>

        <div class="exit-cell"
             style="
                     grid-column: ${board.exitX + 1} / span 2;
                     grid-row   : ${board.height};">
        </div>
    </div>

    <div class="game-btns-container">
        <button id="undoBtn"
                data-url="<c:url value='/rest/protected/match/${match.id}/undo'/>"
                class="btn btn-outline-primary"
                <c:if test="${match.finished}">disabled</c:if>>Undo
        </button>
        <button id="resetBtn"
                data-url="<c:url value='/rest/protected/match/${match.id}/reset'/>"
                class="btn btn-outline-primary"
                <c:if test="${match.finished}">disabled</c:if>>Reset
        </button>
    </div>
</main>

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

    const runOnMatchFinish = (callback, orElse) => {
        const matchUrl = `<c:url value='/rest/protected/match/${match.id}'/>`;

        fetch(matchUrl, {
            method: 'GET',
            headers: {'Content-Type': 'application/json'}
        })
            .then(response => {
                if (!response.ok) {
                    throw new Error(`HTTP error! status: \${response.status}`);
                }
                return response.json();
            })
            .then(matchData => {
                if (matchData.finished === true || matchData.isFinished === true) {
                    callback(matchData);
                } else {
                    orElse()
                }
            })
            .catch(error => {
                console.error('Error checking match status:', error);
            });
    };

    document.querySelectorAll('#undoBtn, #resetBtn')
        .forEach(btn => btn.addEventListener('click', e => {

            e.preventDefault();

            postJson(btn.dataset.url).then(() => location.reload());
        }));

    document.querySelector('.klotski-board').addEventListener('click', e => {

        const button = e.target.closest('.arrow');
        if (!button) return;
        e.preventDefault();

        const tileId = button.closest('.klotski-tile').dataset.tile;
        const direction = button.dataset.dir;
        const url = `<c:url value='/rest/protected/match/${match.id}'/>/tile/\${tileId}/move`;

        postJson(url, {direction})
            .then(() => runOnMatchFinish((matchData) => {
                window.location.href = '<c:url value="/game/results/${match.id}"/>';
            },() => location.reload()))
            .catch(err => console.error(err));
    });


</script>
</body>
</html>
