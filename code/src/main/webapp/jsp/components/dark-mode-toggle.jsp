<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<button class="btn btn-sm" onclick="toggleDarkMode()" title="Toggle Dark Mode">
    <i id="darkModeIcon" class="text-highlight-color fas fa-moon"></i>
</button>

<script src="<c:url value='/js/darkModeToggle.js'/>"></script>