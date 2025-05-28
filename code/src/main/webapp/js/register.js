/**
 * Registration form handler for Klotski application
 */

function getUserFriendlyMessage(serverResponse) {
    let message = 'Registration failed. Please try again.';

    try {
        const data = typeof serverResponse === 'string' ? JSON.parse(serverResponse) : serverResponse;

        const errorCode = data?.message?.['error-code'];
        const errorDetails = data?.message?.['error-details'];
        const serverMessage = data?.message?.message;

        switch (errorCode) {
            case 'EUR10':
                message = 'This email address is already registered. Try logging in instead.';
                break;
            case 'EUR05':
                message = 'Please check your email format and password requirements.';
                break;
            case 'EUR15':
                message = 'We\'re having technical difficulties. Please try again later.';
                break;
            case 'EUR20':
                message = 'Invalid information provided. Please check your details.';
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
        message = 'Unable to create account. Please check your information and try again.';
    }

    return message;
}

function handleRegistrationSubmit(event, contextPath) {
    event.preventDefault();

    const email = document.getElementById('email').value.trim();
    const password = document.getElementById('password').value;
    const errorDiv = document.getElementById('errorMessage');

    errorDiv.textContent = '';
    errorDiv.style.display = 'none';

    fetch(contextPath + '/rest/auth/register', {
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
    const signupForm = document.getElementById('signupForm');
    const contextPath = signupForm.dataset.contextPath;

    signupForm.addEventListener('submit', function(event) {
        handleRegistrationSubmit(event, contextPath);
    });
});