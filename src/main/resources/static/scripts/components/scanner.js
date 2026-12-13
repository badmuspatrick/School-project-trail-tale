// WITH HELP FROM: https://cozmo.github.io/jsQR/

const scanDialog = document.getElementById("scan-dialog");
const scanOpenButton = document.getElementById("scan-open-button");
const scanCloseButton = document.getElementById("scan-close-button");

const scanCodeForm = document.getElementById("scan-code-form");
const scanCodeInput = document.getElementById("scan-code-input");
const scanSubmitButton = document.getElementById("scan-submit-button");
const scanErrorMessage = document.getElementById("scan-error-message");

const scanVideo = document.getElementById("scan-video");
const scanPlaceholder = document.getElementById("scan-placeholder");

const scanStatusTitle = document.getElementById("scan-status-title");
const scanStatusText = document.getElementById("scan-status-text");
const scanRetryButton = document.getElementById("scan-retry-button");

const scanCodeTick = document.getElementById("scan-code-tick");

const proximityErrorMessage = document.getElementById("proximity-error-message");

let scanStream = null;
let scanLoopId = null;
let lastScannedText = null;
let validWaymarkerCode = null;

const scanCanvas = document.createElement("canvas");
const scanContext = scanCanvas.getContext("2d", { willReadFrequently: true });

async function startCamera() {
    scanRetryButton.hidden = true;
    scanStatusTitle.textContent = "Allow access to your camera";
    scanStatusText.textContent = "We'll use your camera to scan the QR code on the waymarker.";

    try {
        scanStream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: "environment" } });
    } catch (error) {
        scanStatusTitle.textContent = "TrailTales Scanner has run into a problem";

        if (error.name === "NotAllowedError"){
            scanStatusText.textContent = "To turn the camera on, click the icon at the left of the address bar, allow the camera, then press Try again. Or type the code below.";
            scanRetryButton.hidden = false;
        } else if (error.name === "NotFoundError") {
            scanStatusText.textContent = "I'm sorry, couldn't find a camera on your device.";
        } else if (error.name === "NotReadableError") {
            scanStatusText.textContent = "We can't seem to access your camera, it might be being used by another application.";
        } else {
            scanStatusText.textContent = "Camera is unavailable, please try again later.";
        }

        return;
    }

    scanVideo.srcObject = scanStream;
    await scanVideo.play();
    scanPlaceholder.hidden = true;
    scanVideo.hidden = false;

    scanLoop();
}

function stopCamera() {
    if (scanStream !== null) {
        scanStream.getTracks().forEach(function(track) {
            track.stop();
        });
        scanStream = null;
    }

    if (scanLoopId !== null) {
        cancelAnimationFrame(scanLoopId);
        scanLoopId = null;
    }

    scanVideo.srcObject = null;
    scanVideo.hidden = true;
    scanPlaceholder.hidden = false;
}

function scanFrame() {
    if (scanVideo.readyState !== scanVideo.HAVE_ENOUGH_DATA) {
        return null;
    }

    scanCanvas.width = scanVideo.videoWidth;
    scanCanvas.height = scanVideo.videoHeight;

    scanContext.drawImage(scanVideo, 0, 0, scanCanvas.width, scanCanvas.height);
    const imageData = scanContext.getImageData(0, 0, scanCanvas.width, scanCanvas.height);

    const code = jsQR(imageData.data, imageData.width, imageData.height, {
        inversionAttempts: "dontInvert"
    });

    return code;
}

function scanLoop() {
    const scanCode = scanFrame();

    if (scanCode !== null) {
        handleScan(scanCode.data);
    }

    scanLoopId = requestAnimationFrame(scanLoop);
}

async function handleScan(code) {
    if (code === lastScannedText) {
        return;
    } else {
        lastScannedText = code;
    }

    try {
        const response = await fetch("/waymarker?accessCodeInput=" + encodeURIComponent(code));

        if (!response.ok) {
            throw new Error(`Waymarker request failed: ${response.status}`);
        }

        const foundCode = await response.text();

        if (foundCode === "") {
            scanErrorMessage.textContent = "That QR code isn't a TrailTales waymarker. Please try another.";
            scanErrorMessage.hidden = false;
            scanCodeTick.hidden = true;

            scanCodeInput.classList.add("scan-code-invalid");
            validWaymarkerCode = null;
            proximityCheck();
            return;
        }

        scanCodeTick.hidden = false;
        scanErrorMessage.hidden = true;
        scanCodeInput.classList.remove("scan-code-invalid");

        scanCodeInput.value = foundCode;
        scanSubmitButton.disabled = false;

        validWaymarkerCode = foundCode;
        proximityCheck();
    } catch (error) {
        console.error('Failed to scan: ', error);
        scanErrorMessage.textContent = 'We could not load the waymarker. Please try again.';
        scanErrorMessage.hidden = false;

        lastScannedText = null;
        return;
    }
}

async function checkEnteredCode() {
    const codeInput = scanCodeInput.value.trim();

    if (codeInput === "") {
        validWaymarkerCode = null;
        proximityCheck();
        return;
    }

    try {
        const response = await fetch("/waymarker?accessCodeInput=" + encodeURIComponent(codeInput));

        if (!response.ok) {
            throw new Error(`Waymarker request failed: ${response.status}`);
        }

        const foundCode = await response.text();

        // Ignore the answer if the user has kept typing since this check started
        if (scanCodeInput.value.trim() !== codeInput) {
            return;
        }

        if (foundCode === "") {
            validWaymarkerCode = null;
            scanCodeTick.hidden = true;
        } else {
            validWaymarkerCode = foundCode;
            scanCodeTick.hidden = false;
        }

        proximityCheck();
    } catch (error) {
        console.error('Failed to check code: ', error);
        validWaymarkerCode = null;
        scanCodeTick.hidden = true;
    }
}

async function proximityCheck() {
    if (locationStatus === "unavailable") {
        proximityErrorMessage.textContent = "Waymarkers cannot be collected without GPS verification"
        proximityErrorMessage.hidden = false;
        return;
    }

    if (locationStatus !== "found") {
        return;
    }

    // Once a valid code has been entered, only that waymarker's distance matters
    if (validWaymarkerCode !== null) {
        try {
            const response = await fetch("/waymarker/proximity?accessCode=" + encodeURIComponent(validWaymarkerCode)
                + "&userLatitude=" + latestUserPosition[0] + "&userLongitude=" + latestUserPosition[1]);

            if (!response.ok) {
                throw new Error(`Proximity request failed: ${response.status}`);
            }

            const isNearWaymarker = await response.text();

            if (isNearWaymarker === "false") {
                proximityErrorMessage.textContent = "You're not close enough to collect this waymarker, but you can still view it.";
                proximityErrorMessage.hidden = false;
            } else {
                proximityErrorMessage.hidden = true;
            }
        } catch (error) {
            console.error('Failed to check distance: ', error);
            proximityErrorMessage.hidden = true;
        }
        return;
    }

    const userPosition = L.latLng(latestUserPosition);
    const waymarkerList = await loadWaymarkers();
    let isInProximity = false;

    for (let i = 0; i < waymarkerList.length; i++) {
        let waymarker = waymarkerList[i];
        const meters = userPosition.distanceTo([waymarker.latitude, waymarker.longitude]);
        if (meters <= 50) {
            isInProximity = true;
        }
    }

    if (isInProximity === false) {
        proximityErrorMessage.textContent = "You must be near a waymarker to collect it!";
        proximityErrorMessage.hidden = false;
    } else {
        proximityErrorMessage.hidden = true;
    }
}

document.addEventListener("trailtales:location-changed", proximityCheck);

scanOpenButton.addEventListener("click", function() {
    scanDialog.showModal();
    startCamera();

    startWatchingLocation();
    proximityCheck();

    scanSubmitButton.disabled = true;
});

scanCloseButton.addEventListener("click", function() {
    scanDialog.close();
});

scanRetryButton.addEventListener("click", function() {
    startCamera();
})

scanCodeInput.addEventListener("input", function() {
    scanSubmitButton.disabled = scanCodeInput.value.trim() === "";
    scanCodeInput.classList.remove("scan-code-invalid");
    scanCodeTick.hidden = true;
    scanErrorMessage.hidden = true;

    validWaymarkerCode = null;
    checkEnteredCode();
});

scanCodeForm.addEventListener("submit", async function(event) {
    event.preventDefault();

    const codeInput = scanCodeInput.value.trim();

    try {
        const response = await fetch("/waymarker?accessCodeInput=" + encodeURIComponent(codeInput));

        if (!response.ok) {
            throw new Error(`Waymarker request failed: ${response.status}`);
        }

        const foundCode = await response.text();

        if (foundCode === "") {
            scanErrorMessage.textContent = "No waymarker found by that code. Please try again.";
            scanErrorMessage.hidden = false;

            scanCodeInput.classList.add("scan-code-invalid");
            return;
        }

        let waymarkerAddress = "/waymarker/" + foundCode;

        if (locationStatus === "found") {
            waymarkerAddress = waymarkerAddress + "?userLatitude=" + latestUserPosition[0] + "&userLongitude=" + latestUserPosition[1];
        }

        window.location.href = waymarkerAddress;
    } catch (error) {
        console.error('Failed to scan: ', error);
        scanErrorMessage.textContent = 'We could not load the waymarker. Please try again.';
        scanErrorMessage.hidden = false;

        lastScannedText = null;
        return;
    }
});

scanDialog.addEventListener("close", function() {
    stopCamera();
    lastScannedText = null;
    validWaymarkerCode = null;
    scanCodeTick.hidden = true;
    scanCodeForm.reset();
    scanErrorMessage.hidden = true;
    scanCodeInput.classList.remove("scan-code-invalid");
    scanSubmitButton.disabled = true;
});