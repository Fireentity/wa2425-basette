<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<button class="btn btn-sm" onclick="toggleDarkMode()" title="Toggle Dark Mode">
    <i id="darkModeIcon" class="text-highlight-color fas fa-moon"></i>
</button>

<script>
    const THEME_KEY = 'klotski-theme';
    const THEME_DARK = 'dark';
    const THEME_LIGHT = 'light';

    const documentElement = document.documentElement;

    function applyTheme(theme) {
        const icon = document.getElementById('darkModeIcon');

        if (theme === THEME_DARK) {
            documentElement.setAttribute('data-theme', THEME_DARK);
            icon.classList.remove('fa-moon');
            icon.classList.add('fa-sun');
        } else {
            documentElement.setAttribute('data-theme', THEME_LIGHT);
            icon.classList.remove('fa-sun');
            icon.classList.add('fa-moon');
        }
    }

    function toggleDarkMode() {
        const currentTheme = documentElement.getAttribute('data-theme');
        const icon = document.getElementById('darkModeIcon');

        if (currentTheme === THEME_DARK) {
            documentElement.setAttribute('data-theme', THEME_LIGHT);
            icon.classList.remove('fa-sun');
            icon.classList.add('fa-moon');
            localStorage.setItem(THEME_KEY, THEME_LIGHT);
        } else {
            documentElement.setAttribute('data-theme', THEME_DARK);
            icon.classList.remove('fa-moon');
            icon.classList.add('fa-sun');
            localStorage.setItem(THEME_KEY, THEME_DARK);
        }
    }

    window.addEventListener('DOMContentLoaded', () => {
        const savedTheme = localStorage.getItem(THEME_KEY);

        if (savedTheme) {
            applyTheme(savedTheme);
        } else {
            const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
            const icon = document.getElementById('darkModeIcon');

            if (prefersDark) {
                icon.classList.remove('fa-moon');
                icon.classList.add('fa-sun');
            } else {
                icon.classList.remove('fa-sun');
                icon.classList.add('fa-moon');
            }
        }
    });

    window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', (e) => {
        if (!localStorage.getItem(THEME_KEY)) {
            applyTheme(e.matches ? THEME_DARK : THEME_LIGHT);
        }
    });
</script>