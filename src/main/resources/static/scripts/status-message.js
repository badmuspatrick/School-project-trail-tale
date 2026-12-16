console.log("Status message script loaded");


const logoutMessage = document.querySelector(".status-message");
const validationMessages = document.querySelectorAll(".login-error");

console.log("Validation message:", validationMessages);

// Logout message timeout
if (logoutMessage) {
    setTimeout(() => {
        logoutMessage.remove();
    }, 4000) // 4 seconds.
}

// Validation message timeout
validationMessages.forEach(message => {
    setTimeout(() => {
        message.remove();
    }, 5000);
});