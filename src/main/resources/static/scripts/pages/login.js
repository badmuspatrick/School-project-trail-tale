console.log("Login script loaded");

const loginToggle = document.getElementById("login-toggle");
const signupToggle = document.getElementById("signup-toggle");
const loginForm = document.getElementById("login-form");
const signupForm = document.getElementById("signup-form");
const formTitle = document.getElementById("form-title");
const container = document.querySelector(".login-container");

// Switches sign up / log in forms based on if isLogin is true or false.
function switchForm(isLogin) {
    loginForm.hidden = !isLogin;
    signupForm.hidden = isLogin;

    loginToggle.classList.toggle("active", isLogin);
    signupToggle.classList.toggle("active", !isLogin);

    formTitle.textContent = isLogin ? "Log in to your account" : "Create an account";
}

loginToggle.addEventListener("click", () => switchForm(true));
signupToggle.addEventListener("click", () => switchForm(false));

document.getElementById("signup-link").addEventListener("click", () => switchForm(false));
document.getElementById("login-link").addEventListener("click", () => switchForm(true));

// Show the sign up form if the server asks for it, or if linked with /login?signup
// (e.g. "Create an account" in the navigation bar's account menu).
const wantsSignup = new URLSearchParams(window.location.search).has("signup");
switchForm(container.dataset.showRegister !== "true" && !wantsSignup);