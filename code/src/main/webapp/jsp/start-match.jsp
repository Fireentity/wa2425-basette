<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<jsp:useBean id="boardsConfig" type="it.unipd.dei.webapp.resource.config.BoardMapConfig" scope="request"/>
<jsp:useBean id="defaultBoard" type="it.unipd.dei.webapp.resource.config.BoardConfig" scope="request"/>
<c:set var="cellSize" value="50"/>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Klotski – Nuova Partita - ${defaultBoard.tiles}</title>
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
<!DOCTYPE html>
<body>
<h1>Klotski – Seleziona Configurazione</h1>

<div class="controls">
    <!-- Form che ricarica la pagina con ?configId=… -->
    <form action="<c:url value='/game/start'/>" method="get">
        <label for="boardSelect">Configurazione:</label>
        <select id="boardSelect"
                name="configId"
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
    </form>

    <button id="startBtn">Avvia</button>
</div>

<!-- griglia generata da defaultBoard -->
<div class="board" style="
        width : ${defaultBoard.width  * cellSize}px;
        height: ${defaultBoard.height * cellSize}px;
        grid-template-columns: repeat(${defaultBoard.width},  ${cellSize}px);
        grid-template-rows   : repeat(${defaultBoard.height}, ${cellSize}px);
        ">
    <c:forEach items="${defaultBoard.tiles}" var="tile">
        <div class="tile ${tile.winning ? 'winning' : ''}"
             style="
                     grid-column: ${tile.x + 1} / span ${tile.width};
                     grid-row   : ${tile.y + 1} / span ${tile.height};
                     "></div>
    </c:forEach>
    <div class="exit-cell"
         style="
                 grid-column: ${defaultBoard.exitX + 1};
                 grid-row   : ${defaultBoard.exitY + 1};
                 ">
    </div>
</div>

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
