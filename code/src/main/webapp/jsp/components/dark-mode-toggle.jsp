<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<button class="btn btn-sm" onclick="toggleDarkMode()" title="Toggle Dark Mode">
    <i id="darkModeIcon" class="text-highlight-color fas fa-moon"></i>
</button>

<script>

    const THEME_KEY = 'theme';
    const THEME_DARK = 'dark';
    const THEME_LIGHT = 'light';

    function applyTheme(theme) {
        const body = document.body;
        const icon = document.getElementById('darkModeIcon');

        if (theme === THEME_DARK) {
            body.classList.add('dark-mode');
            icon.classList.remove('fa-moon');
            icon.classList.add('fa-sun');
        } else {
            body.classList.remove('dark-mode');
            icon.classList.remove('fa-sun');
            icon.classList.add('fa-moon');
        }
    }

    function toggleDarkMode() {
        const body = document.body;
        const icon = document.getElementById('darkModeIcon');

        body.classList.toggle('dark-mode');

        if (body.classList.contains('dark-mode')) {
            icon.classList.remove('fa-moon');
            icon.classList.add('fa-sun');
            localStorage.setItem(THEME_KEY, THEME_DARK);
        } else {
            icon.classList.remove('fa-sun');
            icon.classList.add('fa-moon');
            localStorage.setItem(THEME_KEY, THEME_LIGHT);
        }
    }

    window.addEventListener('DOMContentLoaded', () => {
        const savedTheme = localStorage.getItem(THEME_KEY) || THEME_LIGHT;
        applyTheme(savedTheme);
    });
</script>