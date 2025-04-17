<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:useBean id="boardsConfig" type="it.unipd.dei.webapp.resource.config.BoardMapConfig" scope="request"/>
<jsp:useBean id="defaultBoard" type="it.unipd.dei.webapp.resource.config.BoardConfig" scope="request"/>
<c:set var="cellSize" value="50"/>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Klotski – Nuova Partita</title>
    <style>
        .board {
            display: grid;
            grid-gap: 1px;
            border: 2px solid #000;
            margin: 20px auto;
            background-color: #000;
        }

        .board div {
            background-color: #fff;
        }

        .exit-cell {
            background-color: red;
            opacity: .5;
        }

        .tile {
            background-color: #ccc;
            border: 1px solid #333;
            position: relative;
        }

        .tile.winning {
            background-color: #aaffaa;
        }

        .controls {
            text-align: center;
            margin-bottom: 20px;
        }

        select, button {
            font-size: 1rem;
            padding: 5px 10px;
        }
    </style>
</head>
<body>
<h1>Klotski – Seleziona Configurazione</h1>

<div class="controls">
    <label for="boardSelect">Configurazione:</label>
    <select id="boardSelect">
        <c:forEach items="${boardsConfig.configurationNames}" var="cfg">
            <option value="${cfg}">${cfg}</option>
        </c:forEach>
    </select>
    <button id="startBtn">Avvia</button>
</div>

<div class="board"
     style="
             width : ${defaultBoard.width  * cellSize}px;
             height: ${defaultBoard.height * cellSize}px;
             grid-template-columns: repeat(${defaultBoard.width},  ${cellSize}px);
             grid-template-rows   : repeat(${defaultBoard.height}, ${cellSize}px);">
    <c:forEach items="${defaultBoard.tiles}" var="tile">
        <div class="tile ${tile.winning ? 'winning' : ''}"
             style="
                     grid-column: ${tile.x + 1} / span ${tile.width};
                     grid-row   : ${tile.y + 1} / span ${tile.height};">
        </div>
    </c:forEach>
    <div class="exit-cell"
         style="
                 grid-column: ${defaultBoard.exitX + 1};
                 grid-row   : ${defaultBoard.exitY + 1};">
    </div>
</div>

<script>
    const cellSize = ${cellSize};

    const postJson = (method, url, body = {}) =>
        fetch(url, {
            method: method,
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(body)
        }).then(r => {
            if (!r.ok) throw new Error(r.statusText);
        });

    // Avvia la partita
    document.getElementById('startBtn').addEventListener('click', () => {
        const cfg = document.getElementById('boardSelect').value;
        postJson('POST','<c:url value="/rest/protected/match/"/>', {configuration: cfg})
            .then(() => window.location.href = '<c:url value="/game"/>')
            .catch(err => console.error(err));
    });

    document.getElementById('boardSelect').addEventListener('change', e => {
        const sel = e.target.value;
        postJson('GET', `<c:url value="/game/start?configId=\${sel}"/>`).catch(err => console.error(err));
    });
</script>
</body>
</html>
