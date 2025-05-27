<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"  uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:useBean id="historyPage"
             type="it.unipd.dei.webapp.bean.MatchHistoryPage"
             scope="request"/>

<c:if test="${historyPage != null}">
    <h2>Your match history</h2>

    <c:choose>
        <c:when test="${empty historyPage.matches}">
            <p>No matches found.</p>
        </c:when>

        <c:otherwise>
            <ul class="list-group mb-3">
                <c:forEach items="${historyPage.matches}" var="m">
                    <li class="list-group-item d-flex justify-content-between">
                        Match #${m.id}

                        <a class="btn btn-sm btn-outline-primary"
                           href="<c:url value='/game/play?matchId=${m.id}'/>">Open</a>
                    </li>
                </c:forEach>
            </ul>

            <nav>
                <ul class="pagination">
                    <c:if test="${historyPage.hasPrevious}">
                        <li class="page-item">
                            <a class="page-link"
                               href="<c:url value='/home?pageNumber=${historyPage.pageNumber-1}&pageSize=${historyPage.pageSize}'/>">
                                &laquo; Previous
                            </a>
                        </li>
                    </c:if>

                    <c:if test="${historyPage.hasNext}">
                        <li class="page-item">
                            <a class="page-link"
                               href="<c:url value='/home?pageNumber=${historyPage.pageNumber+1}&pageSize=${historyPage.pageSize}'/>">
                                Next &raquo;
                            </a>
                        </li>
                    </c:if>
                </ul>
            </nav>
        </c:otherwise>
    </c:choose>
</c:if>

