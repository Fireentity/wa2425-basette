/**
 * Start match functionality for Klotski application
 */

/**
 * Handle the start match button click
 * @param {string} contextPath - The application context path
 */
function handleStartMatch(contextPath) {

    const selectedConfig = document.getElementById('boardSelect').value;

    fetch(contextPath + '/rest/protected/match', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({configuration: selectedConfig})
    })
        .then(response => {
            if (!response.ok) {
                throw new Error(response.statusText);
            }
            return response.json();
        })
        .then(() => {
            window.location.href = contextPath + '/game/play';
        })
        .catch(error => {
            console.error('Error starting match:', error);
            alert('Failed to start the game. Please try again.');
        });
}

/**
 * Initialize start match functionality when DOM is ready
 */
function initializeStartMatch() {
    const startButton = document.getElementById('startBtn');
    //const form = document.querySelector('form[action*="game/start"]');
    const form = document.getElementById('boardConfigForm');


    if (!startButton) {
        console.error('Start button not found');
        return;
    }

    if (!form) {
        console.error('Form not found');
        return;
    }

    const contextPath = form.dataset.contextPath;

    startButton.addEventListener('click', function(event) {
        event.preventDefault();
        handleStartMatch(contextPath);
    });
}

// Initialize when DOM is ready
document.addEventListener('DOMContentLoaded', initializeStartMatch);