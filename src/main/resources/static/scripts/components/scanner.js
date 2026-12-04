const scanDialog = document.getElementById("scan-dialog");
const scanOpenButton = document.getElementById("scan-open-button");
const scanCloseButton = document.getElementById("scan-close-button");

const scanCodeForm = document.getElementById("scan-code-form");
const scanCodeInput = document.getElementById("scan-code-input");
const scanSubmitButton = document.getElementById("scan-submit-button");
const scanErrorMessage = document.getElementById("scan-error-message");

scanOpenButton.addEventListener("click", function() {
    scanDialog.showModal();
    scanSubmitButton.disabled = true;
});

scanCloseButton.addEventListener("click", function() {
    scanDialog.close();
});

scanCodeInput.addEventListener("input", function() {
    scanSubmitButton.disabled = scanCodeInput.value.trim() === "";
    scanCodeInput.classList.remove("scan-code-invalid");
    scanErrorMessage.hidden = true;
});

scanCodeForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const codeInput = scanCodeInput.value.trim();

    const response = await fetch("/waymarker?accessCodeInput=" + encodeURIComponent(codeInput));
    const foundCode = await response.text();

    if (foundCode === "") {
        scanErrorMessage.textContent = "No waymarker found by that code. Please try again.";
        scanErrorMessage.hidden = false;

        scanCodeInput.classList.add("scan-code-invalid");
        return;
    }

    window.location.href = "/waymarker/" + foundCode;
});

scanDialog.addEventListener("close", function() {
    scanCodeForm.reset();
    scanErrorMessage.hidden = true;
    scanCodeInput.classList.remove("scan-code-invalid");
    scanSubmitButton.disabled = true;
});