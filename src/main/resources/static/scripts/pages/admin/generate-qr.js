// BUILT FROM: https://davidshimjs.github.io/qrcodejs/

const qrButtons = document.querySelectorAll(".qr-button");

qrButtons.forEach(function(qrButton) {
    qrButton.addEventListener("click", function() {
        const qrElement = qrButton.parentElement.querySelector(".waymarker-qr");
        const tempQR = document.createElement("div");
        new QRCode(tempQR, qrElement.dataset.accessCode);

        const qrCanvas = document.createElement("canvas");
        qrCanvas.setAttribute("width", 256);
        qrCanvas.setAttribute("height", 280);

        qrElement.appendChild(qrCanvas);

        const canvasContext = qrCanvas.getContext("2d");
        canvasContext.fillStyle = "white";
        canvasContext.fillRect(0, 0, 256, 280);

        const canvasQR = tempQR.querySelector("canvas");
        canvasContext.drawImage(canvasQR, 0, 0);

        canvasContext.fillStyle = "black";
        canvasContext.font = "18px monospace";
        canvasContext.textAlign = "center";
        canvasContext.fillText(qrElement.dataset.accessCode, 128, 275);

        const textWidth = canvasContext.measureText(qrElement.dataset.accessCode).width;
        const edgeGap = 10;
        const textGap = 8;
        const lineLength = 128 - textWidth / 2 - textGap - edgeGap;

        canvasContext.fillRect(edgeGap, 268, lineLength, 2);
        canvasContext.fillRect(128 + textWidth / 2 + textGap, 268, lineLength, 2);
    }, { once: true });
});