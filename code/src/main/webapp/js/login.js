// Intercepts the form submission and sends a JSON payload via fetch
document.getElementById('loginForm').addEventListener('submit', function(e) {
    e.preventDefault(); // Prevent the default form submission

    // Retrieve input values
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;

    // Create the payload as JSON
    const payload = { email: email, password: password };

    // Use fetch to send the POST request with JSON body
    fetch('/simple-servlet-1.00/rest/auth/login', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(payload)
    })
        .then(response => {
            if (!response.ok) {
                return response.text().then(text => { throw new Error(text); });
            }
            return response.json();
        })
        .then(data => {
            // Handle success (for example, redirect to a homepage)
            console.log('Success:', data);
            window.location.href = '/simple-servlet-1.00/game';
        })
        .catch(error => {
            // Display the error message on the page
            const errorElem = document.getElementById('errorMessage');
            errorElem.textContent = error.message;
            errorElem.style.display = 'block';
            console.error('Error:', error);
        });
});