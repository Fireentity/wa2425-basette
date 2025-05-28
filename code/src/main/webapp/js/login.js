/**
 * Login form handler for Klotski application
 */

function getUserFriendlyMessage(serverResponse) {

    let message = 'Something went wrong. Please try again.';

    try {
        const data = typeof serverResponse === 'string' ? JSON.parse(serverResponse) : serverResponse;

        const errorCode = data?.message?.['error-code'];
        const errorDetails = data?.message?.['error-details'];
        const serverMessage = data?.message?.message;

        switch (errorCode) {
            case 'EUL05':
                message = 'Please check your email and password format.';
                break;
            case 'EUL10':
                message = 'We\'re having technical difficulties. Please try again later.';
                break;
            default:
                if (errorDetails) {
                    message = errorDetails;
                } else if (serverMessage) {
                    message = serverMessage;
                }
                break;
        }
    } catch (e) {
        console.error('Error parsing server response:', e);
        message = 'Login failed. Please check your credentials and try again.';
    }

    return message;
}

function handleLoginSubmit(event, contextPath) {
    event.preventDefault();

    const email = document.getElementById('email').value.trim();
    const password = document.getElementById('password').value;
    const errorDiv = document.getElementById('errorMessage');

    // Clear previous error
    errorDiv.textContent = '';
    errorDiv.style.display = 'none';

    fetch(contextPath + '/rest/auth/login', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify({email, password})
    })
        .then(async response => {
            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText);
            }
            return response.json();
        })
        .then(() => {
            window.location.href = contextPath + '/home';
        })
        .catch(error => {
            const userMessage = getUserFriendlyMessage(error.message);
            errorDiv.textContent = userMessage;
            errorDiv.style.display = 'block';
            errorDiv.focus();
        });
}


document.addEventListener('DOMContentLoaded', function() {
    const loginForm = document.getElementById('loginForm');
    const contextPath = loginForm.dataset.contextPath;

    loginForm.addEventListener('submit', function(event) {
        handleLoginSubmit(event, contextPath);
    });
});