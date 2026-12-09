// BUILT FROM: https://davidshimjs.github.io/qrcodejs/

function createQrCanvas(accessCode) {
    const tempQR = document.createElement("div");
    new QRCode(tempQR, window.location.origin + "/waymarker/" + accessCode);

    const margin = 40;
    const canvasSize = 256 + margin * 2;
    const centre = canvasSize / 2;
    const textBaseline = margin + 256 + 19;

    const qrCanvas = document.createElement("canvas");
    qrCanvas.setAttribute("width", canvasSize);
    qrCanvas.setAttribute("height", canvasSize);

    const canvasContext = qrCanvas.getContext("2d");
    canvasContext.fillStyle = "white";
    canvasContext.fillRect(0, 0, canvasSize, canvasSize);

    const canvasQR = tempQR.querySelector("canvas");
    canvasContext.drawImage(canvasQR, margin, margin);

    canvasContext.fillStyle = "black";
    canvasContext.font = "18px monospace";
    canvasContext.textAlign = "center";
    canvasContext.fillText(accessCode, centre, textBaseline);

    const textWidth = canvasContext.measureText(accessCode).width;
    const textGap = 8;
    const lineLength = centre - textWidth / 2 - textGap - margin;

    canvasContext.fillRect(margin, textBaseline - 7, lineLength, 2);
    canvasContext.fillRect(centre + textWidth / 2 + textGap, textBaseline - 7, lineLength, 2);

    return qrCanvas;
}

const qrButtons = document.querySelectorAll(".qr-button");

qrButtons.forEach(function(qrButton) {
    qrButton.addEventListener("click", function() {
        const qrElement = qrButton.parentElement.querySelector(".waymarker-qr");
        const accessCode = qrElement.dataset.accessCode;

        try {
            const qrCanvas = createQrCanvas(accessCode);

            const downloadLink = document.createElement("a");
            downloadLink.href = qrCanvas.toDataURL("image/png");
            downloadLink.download = "waymarker-" + accessCode + ".png";
            downloadLink.textContent = "Download QR";

            qrElement.appendChild(qrCanvas);
            qrElement.appendChild(downloadLink);
        } catch (error) {
            qrElement.textContent = "Sorry, the QR code couldn't be generated. Please reload the page and try again.";
        }
    }, { once: true });
});
