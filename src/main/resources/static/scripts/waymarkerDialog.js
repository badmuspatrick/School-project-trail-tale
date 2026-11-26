const codeDialog = document.getElementById("waymarker-dialog");

const codeForm = document.getElementById("code-submit-form");
const accessCodeInput = document.getElementById("accessCodeInput");
const codeErrorMessage = document.getElementById("code-submit-error-message");

// Clears the form and hides the error message when a user closes the dialog, so the dialog is clear when reopened
codeDialog.addEventListener("close", function (event) {
    codeForm.reset();
    codeErrorMessage.hidden = true;
});

// When a user submits from the form in the dialog.
codeForm.addEventListener("submit", async function (event) {

    // Prevents the page from refreshing/reloading automatically on submission
    event.preventDefault();

    // Takes the input of the text, trims the contents of blank space on either side
    const codeEntry = accessCodeInput.value.trim();

    // If the entered code is empty after trimming, it returns an error message
    if (codeEntry === "") {
        codeErrorMessage.textContent = "Please enter a code.";
        codeErrorMessage.hidden = false;
        return;
    }

    // The browser sends a fetch to the server, which uses the codeToWaymarker function
    // in WaymarkerController.java to ensure the entered access code belongs to a valid and existing waymarker.
    // codeToWaymarker then returns the access code of the waymarker within the server's response.
    const response = await fetch("/waymarker?accessCodeInput=" + encodeURIComponent(codeEntry));

    // Sets foundCode to the text content of the reply, which is the returned accessCode from codeToWaymarker
    const foundCode = await response.text();

    // If the returned access code is empty, meaning the function could not find a matching waymarker,
    // the dialog flags it and displays an error message
    if (foundCode === "") {
        codeErrorMessage.textContent = "Code not found, please try again.";
        codeErrorMessage.hidden = false;
        return;
    }

    // If the access code is valid, the user is taken to that waymarker's page
    window.location.href = "/waymarker/" + foundCode;
});