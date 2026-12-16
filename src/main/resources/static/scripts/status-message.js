console.log("Status message script loaded");


const logoutMessage = document.querySelector(".status-message");
const validationMessages = document.querySelectorAll(".login-error");
const statusMessage = document.querySelector(".status-message, .admin-accounts-confirmation");


console.log("Validation message:", validationMessages);

// Logout message timeout
if (logoutMessage) {
    setTimeout(() => {
        logoutMessage.remove();
    }, 4000) // 4 seconds.
}

// Status message timeout
if (statusMessage) {
    setTimeout(() => {
        statusMessage.remove();
    }, 4000);
}

// Validation message timeout
validationMessages.forEach(message => {
    setTimeout(() => {
        message.remove();
    }, 5000);
});