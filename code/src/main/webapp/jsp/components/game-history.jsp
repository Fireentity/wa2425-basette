<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<div>

    <c:if test="${not empty sessionScope.user}">
        <h2>Your Match History</h2>
        <div id="matchHistory">
            <ul id="matchList">
                <%--    --%>
            </ul>
        </div>

        <script type="text/javascript">
            let userId = "${sessionScope.user.id()}";
            let url = "<%= request.getContextPath() %>/rest/protected/user/" + userId + "/match?pageNumber=1&pageSize=10";

            fetch(url, {
                method: 'GET',
                headers: {
                    'Authorization': 'Bearer ' + '${sessionScope.token}'
                }
            })
                .then(response => response.json())
                .then(data => {
                    console.log('Received data:', data);

                    let matches = data["resource-list"] || [];

                    // Get the match-history div
                    let matchHistoryList = document.getElementById('matchList');

                    if (matches.length > 0) {
                        // Loop through matches and create list items
                        matches.forEach(match => {
                            let createdAt = new Date(match.createdAt);  // Convert timestamp to Date object
                            let formattedDate = createdAt.toLocaleString();  // Format the date
                            let li = document.createElement('li');
                            li.id = match.boardId;

                            li.textContent = `Match ID: \${match.id}, Board ID: \${match.boardId}, Created At: \${formattedDate}`;

                            li.addEventListener('click', () => {
                                window.location.href = "<%= request.getContextPath() %>/game/play?matchId=" + match.id;
                            });
                            matchHistoryList.appendChild(li);
                        });

                    } else {
                        matchHistoryList.innerHTML = "<p>No matches found.</p>";
                    }
                })
                .catch(error => {
                    console.error('Error fetching match history:', error);
                    let matchHistoryDiv = document.getElementById('matchHistory');
                    matchHistoryDiv.innerHTML = "<p>Error fetching match history. Please try again later.</p>";
                });

        </script>
    </c:if>

</div>
