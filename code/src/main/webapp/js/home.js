// Dynamically update navbar based on user login status
const isLoggedIn = true;
const loginLink = document.querySelector('.nav-right .login');
const signupLink = document.querySelector('.nav-right .signup');
const logoutLink = document.querySelector('.nav-right .logout');

const introductionLink = document.querySelector('.nav-left .introduction');
const historyLink = document.querySelector('.nav-left .history');

const gameIntroduction = document.getElementById('game-introduction');
const gameHistory = document.getElementById('game-history');


if (isLoggedIn) {
    loginLink.style.display = 'none'; // Replace "User" with actual user data
    signupLink.style.display = 'none'; // Hide the signup link if logged in
    logoutLink.style.display = 'inline-block'; // Show logout if logged in
    historyLink.style.display = 'inline-block'; // Show "Game History" link
} else {
    loginLink.textContent = 'Log In';
    signupLink.style.display = 'inline-block';
    logoutLink.style.display = 'none'; // Hide logout if not logged in
    historyLink.style.display = 'none'; // Hide "Game History" tab if not logged in
}

// Toggle Game Introduction and Game History
introductionLink.addEventListener('click', () => {
    gameIntroduction.style.display = 'block'; // Hide game introduction
    gameHistory.style.display = 'none'; // Show game history
});

historyLink.addEventListener('click', () => {
    gameIntroduction.style.display = 'none'; // Hide game introduction
    gameHistory.style.display = 'block'; // Show game history
});


