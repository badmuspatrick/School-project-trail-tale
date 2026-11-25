const statusMessage = document.querySelector(".status-message");

// Status message timeout
if (statusMessage) {
    setTimeout(() => {
        statusMessage.remove();
    }, 4000) // 4 seconds.
}