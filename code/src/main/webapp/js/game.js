/**
 * Game functionality for Klotski application
 */

/**
 * Send a POST request with JSON payload
 * @param {string} url - The URL to send the request to
 * @param {Object} body - The request body (optional)
 * @returns {Promise} - The fetch promise
 */
function postJson(url, body = {}) {
    return fetch(url, {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: Object.keys(body).length ? JSON.stringify(body) : null
    })
        .then(response => {
            if (!response.ok) {
                throw new Error(response.statusText);
            }
            return response;
        });
}

/**
 * Check if match is finished and run appropriate callback
 * @param {Function} callback - Function to run if match is finished
 * @param {Function} orElse - Function to run if match is not finished
 * @param {string} matchUrl - URL to check match status
 */
function runOnMatchFinish(callback, orElse, matchUrl) {
    fetch(matchUrl, {
        method: 'GET',
        headers: {'Content-Type': 'application/json'}
    })
        .then(response => {
            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }
            return response.json();
        })
        .then(matchData => {
            if (matchData.finished === true || matchData.isFinished === true) {
                callback(matchData);
            } else {
                orElse();
            }
        })
        .catch(error => {
            console.error('Error checking match status:', error);
            orElse();
        });
}

/**
 * Handle undo button click
 * @param {string} undoUrl - The URL for undo action
 */
function handleUndoClick(undoUrl) {
    postJson(undoUrl)
        .then(() => {
            location.reload();
        })
        .catch(error => {
            console.error('Error during undo:', error);
            alert('Failed to undo move. Please try again.');
        });
}

/**
 * Handle reset button click
 * @param {string} resetUrl - The URL for reset action
 */
function handleResetClick(resetUrl) {
    postJson(resetUrl)
        .then(() => {
            location.reload();
        })
        .catch(error => {
            console.error('Error during reset:', error);
            alert('Failed to reset game. Please try again.');
        });
}

/**
 * Handle tile move click
 * @param {string} contextPath - The application context path
 * @param {string} matchId - The current match ID
 * @param {string} tileId - The ID of the tile to move
 * @param {string} direction - The direction to move
 * @param {string} resultsUrl - URL to redirect to when match is finished
 */
function handleTileMove(contextPath, matchId, tileId, direction, resultsUrl) {
    const url = `${contextPath}/rest/protected/match/${matchId}/tile/${tileId}/move`;
    const matchUrl = `${contextPath}/rest/protected/match/${matchId}`;

    postJson(url, {direction})
        .then(() => {
            runOnMatchFinish(
                (matchData) => {
                    // Match finished - redirect to results
                    window.location.href = resultsUrl;
                },
                () => {
                    // Match not finished - reload page
                    location.reload();
                },
                matchUrl
            );
        })
        .catch(error => {
            console.error('Error during tile move:', error);
            alert('Failed to move tile. Please try again.');
        });
}

/**
 * Initialize game functionality
 */
function initializeGame() {
    const gameBoard = document.getElementById('klotskiBoard');
    const undoButton = document.getElementById('undoBtn');
    const resetButton = document.getElementById('resetBtn');

    if (!gameBoard) {
        console.error('Game board not found');
        return;
    }

    const contextPath = gameBoard.dataset.contextPath;
    const matchId = gameBoard.dataset.matchId;
    const resultsUrl = gameBoard.dataset.resultsUrl;

    if (!contextPath || !matchId) {
        console.error('Missing game configuration data');
        return;
    }

    if (undoButton) {
        const undoUrl = undoButton.dataset.url;
        if (undoUrl) {
            undoButton.addEventListener('click', function(event) {
                event.preventDefault();
                handleUndoClick(undoUrl);
            });
        }
    }

    if (resetButton) {
        const resetUrl = resetButton.dataset.url;
        if (resetUrl) {
            resetButton.addEventListener('click', function(event) {
                event.preventDefault();
                handleResetClick(resetUrl);
            });
        }
    }

    if (gameBoard) {
        gameBoard.addEventListener('click', function(event) {
            const button = event.target.closest('.arrow');
            if (!button) return;

            event.preventDefault();

            const tileElement = button.closest('.klotski-tile');
            if (!tileElement) return;

            const tileId = tileElement.dataset.tile;
            const direction = button.dataset.dir;

            if (!tileId || !direction) {
                console.error('Missing tile ID or direction');
                return;
            }

            handleTileMove(contextPath, matchId, tileId, direction, resultsUrl);
        });
    }
}

document.addEventListener('DOMContentLoaded', initializeGame);