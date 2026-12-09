// BUILT FROM: https://davidshimjs.github.io/qrcodejs/

const qrButtons = document.querySelectorAll(".qr-button");

qrButtons.forEach(function(qrButton) {
    qrButton.addEventListener("click", function() {
        const qrElement = qrButton.parentElement.querySelector(".waymarker-qr");
        const tempQR = document.createElement("div");
        new QRCode(tempQR, qrElement.dataset.accessCode);

        const margin = 40;
        const canvasSize = 256 + margin * 2;
        const centre = canvasSize / 2;
        const textBaseline = margin + 256 + 19;

        const qrCanvas = document.createElement("canvas");
        qrCanvas.setAttribute("width", canvasSize);
        qrCanvas.setAttribute("height", canvasSize);

        qrElement.appendChild(qrCanvas);

        const canvasContext = qrCanvas.getContext("2d");
        canvasContext.fillStyle = "white";
        canvasContext.fillRect(0, 0, canvasSize, canvasSize);

        const canvasQR = tempQR.querySelector("canvas");
        canvasContext.drawImage(canvasQR, margin, margin);

        canvasContext.fillStyle = "black";
        canvasContext.font = "18px monospace";
        canvasContext.textAlign = "center";
        canvasContext.fillText(qrElement.dataset.accessCode, centre, textBaseline);

        const textWidth = canvasContext.measureText(qrElement.dataset.accessCode).width;
        const textGap = 8;
        const lineLength = centre - textWidth / 2 - textGap - margin;

        canvasContext.fillRect(margin, textBaseline - 7, lineLength, 2);
        canvasContext.fillRect(centre + textWidth / 2 + textGap, textBaseline - 7, lineLength, 2);

        const downloadLink = document.createElement("a");
        downloadLink.href = qrCanvas.toDataURL("image/png");
        downloadLink.download = "waymarker-" + qrElement.dataset.accessCode + ".png";
        downloadLink.textContent = "Download QR";

        qrElement.appendChild(downloadLink);
    }, { once: true });
});