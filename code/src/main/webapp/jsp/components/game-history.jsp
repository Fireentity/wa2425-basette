<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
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
                        <div class="d-flex flex-column align-items-right">
                            Match #${m.id}
                            <span class="badge ${m.finished ? 'bg-success' : 'bg-warning'} mb-1">
                                <c:choose>
                                    <c:when test="${m.finished}">
                                        <i class="fas fa-check-circle me-1"></i>Completed
                                    </c:when>
                                    <c:otherwise>
                                        <i class="fas fa-clock me-1"></i>In Progress
                                    </c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                        <c:choose>
                            <c:when test="${m.createdAt != null}">
                                <!-- Convert milliseconds to Date object and format it -->
                                <jsp:useBean id="dateValue" class="java.util.Date"/>
                                <jsp:setProperty name="dateValue" property="time" value="${m.createdAt}"/>
                                Created: <fmt:formatDate value="${dateValue}" pattern="MMM dd, yyyy 'at' HH:mm"/>
                            </c:when>
                            <c:otherwise>
                                Date not available
                            </c:otherwise>
                        </c:choose>

                        <a class="btn btn-outline-primary"
                           href="<c:url value='/game/play?matchId=${m.id}'/>">
                            <c:choose>
                                <c:when test="${m.finished}">
                                    <i class="fas fa-eye me-1"></i>View Results
                                </c:when>
                                <c:otherwise>
                                    <i class="fas fa-play me-1"></i>Continue
                                </c:otherwise>
                            </c:choose>
                        </a>

                    </li>
                </c:forEach>
            </ul>

            <nav>
                <ul class="pagination justify-content-center">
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

