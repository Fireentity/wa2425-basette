<%@ page contentType="text/html; charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Home - Klotski</title>
</head>
<body>

<div class="container">
    <h1>Welcome to Klotski!</h1>

    <c:if test="${not empty sessionScope.user}">
        <p>Hello, ${sessionScope.user.email()}!</p> <!-- Display user's email -->
    </c:if>

    <c:if test="${empty sessionScope.user}">
        <p>Please <a href="<c:url value='/login'/>">login</a> to continue.</p> <!-- If not logged in -->
    </c:if>

</div>

</body>
</html>
