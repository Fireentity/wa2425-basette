/**
 * Dark mode toggle functionality for Klotski application
 */

// Constants
const THEME_KEY = 'klotski-theme';
const THEME_DARK = 'dark';
const THEME_LIGHT = 'light';

const documentElement = document.documentElement;

/**
 * Apply the specified theme to the document
 * @param {string} theme - Either 'dark' or 'light'
 */
function applyTheme(theme) {
    const icon = document.getElementById('darkModeIcon');

    if (theme === THEME_DARK) {
        documentElement.setAttribute('data-theme', THEME_DARK);
        if (icon) {
            icon.classList.remove('fa-moon');
            icon.classList.add('fa-sun');
        }
    } else {
        documentElement.setAttribute('data-theme', THEME_LIGHT);
        if (icon) {
            icon.classList.remove('fa-sun');
            icon.classList.add('fa-moon');
        }
    }
}

/**
 * Toggle between dark and light themes
 */
function toggleDarkMode() {
    const currentTheme = documentElement.getAttribute('data-theme');
    const newTheme = currentTheme === THEME_DARK ? THEME_LIGHT : THEME_DARK;

    applyTheme(newTheme);
    localStorage.setItem(THEME_KEY, newTheme);
}

/**
 * Initialize theme on page load
 */
function initializeTheme() {
    const savedTheme = localStorage.getItem(THEME_KEY);

    if (savedTheme) {
        applyTheme(savedTheme);
    } else {
        const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
        const icon = document.getElementById('darkModeIcon');

        if (prefersDark && icon) {
            icon.classList.remove('fa-moon');
            icon.classList.add('fa-sun');
        }
    }
}

window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', (e) => {
    if (!localStorage.getItem(THEME_KEY)) {
        applyTheme(e.matches ? THEME_DARK : THEME_LIGHT);
    }
});

window.addEventListener('DOMContentLoaded', initializeTheme);