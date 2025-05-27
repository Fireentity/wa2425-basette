<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c"  uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:useBean id="historyPage"
             type="it.unipd.dei.webapp.bean.MatchHistoryPage"
             scope="request"/>

<c:if test="${historyPage != null}">
    <h2 class="text-primary">Your match history</h2>

    <c:choose>
        <c:when test="${empty historyPage.matches}">
            <p class="text-primary">No matches found.</p>
        </c:when>

        <c:otherwise>
            <ul class="list-group list-group-flush mb-2">
                <c:forEach items="${historyPage.matches}" var="m">
                    <li class="list-group-item d-flex justify-content-between text-primary">
                        Match #${m.id}
                        <p>
                            Status:
                            <c:choose>
                                <c:when test="${m.finished}">
                                    finished
                                </c:when>
                                <c:otherwise>
                                    unfinished
                                </c:otherwise>
                            </c:choose>
                        </p>
                        <c:choose>
                            <c:when test="${m.createdAt != null}">
                                ${m.createdAt}
<%--                              TODO:  DATE--%>
                            </c:when>
                            <c:otherwise>
                                Date not available
                            </c:otherwise>
                        </c:choose>
                        <a class="btn btn-outline-primary"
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

