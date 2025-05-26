<%@ page contentType="text/html;charset=utf-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<button class="btn btn-sm" onclick="toggleDarkMode()" title="Toggle Dark Mode">
    <i id="darkModeIcon" class="text-highlight-color fas fa-moon"></i>
</button>

<script>
    const THEME_KEY = 'klotski-theme';
    const THEME_DARK = 'dark';
    const THEME_LIGHT = 'light';

    // Get the root document element for setting data attributes
    const documentElement = document.documentElement;

    function applyTheme(theme) {
        const icon = document.getElementById('darkModeIcon');

        if (theme === THEME_DARK) {
            // Set data attribute for dark theme
            documentElement.setAttribute('data-theme', THEME_DARK);
            icon.classList.remove('fa-moon');
            icon.classList.add('fa-sun');
        } else {
            // Set data attribute for light theme (overrides system preference)
            documentElement.setAttribute('data-theme', THEME_LIGHT);
            icon.classList.remove('fa-sun');
            icon.classList.add('fa-moon');
        }
    }

    function toggleDarkMode() {
        const currentTheme = documentElement.getAttribute('data-theme');
        const icon = document.getElementById('darkModeIcon');

        if (currentTheme === THEME_DARK) {
            // Switch to light mode
            documentElement.setAttribute('data-theme', THEME_LIGHT);
            icon.classList.remove('fa-sun');
            icon.classList.add('fa-moon');
            localStorage.setItem(THEME_KEY, THEME_LIGHT);
            console.log('Switched to light mode');
        } else {
            // Switch to dark mode
            documentElement.setAttribute('data-theme', THEME_DARK);
            icon.classList.remove('fa-moon');
            icon.classList.add('fa-sun');
            localStorage.setItem(THEME_KEY, THEME_DARK);
            console.log('Switched to dark mode');
        }
    }

    // Initialize theme on page load
    window.addEventListener('DOMContentLoaded', () => {
        // Check for saved theme preference
        const savedTheme = localStorage.getItem(THEME_KEY);

        if (savedTheme) {
            // User has a saved preference - use it
            applyTheme(savedTheme);
        } else {
            // No saved preference - let CSS handle system preference
            // Don't set any data-theme attribute so CSS media query can work
            const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
            const icon = document.getElementById('darkModeIcon');

            // Just update the icon to match system preference
            if (prefersDark) {
                icon.classList.remove('fa-moon');
                icon.classList.add('fa-sun');
            } else {
                icon.classList.remove('fa-sun');
                icon.classList.add('fa-moon');
            }
        }
    });

    // Listen for system theme changes
    window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', (e) => {
        // Only apply system preference if user hasn't manually set a theme
        if (!localStorage.getItem(THEME_KEY)) {
            applyTheme(e.matches ? THEME_DARK : THEME_LIGHT);
        }
    });
</script>