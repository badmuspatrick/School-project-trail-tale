// BUILT FROM: https://davidshimjs.github.io/qrcodejs/

const qrButtons = document.querySelectorAll(".qr-button");

qrButtons.forEach(function(qrButton) {
    qrButton.addEventListener("click", function() {
        const qrElement = qrButton.parentElement.querySelector(".waymarker-qr");
        new QRCode(qrElement, qrElement.dataset.accessCode);
    }, { once: true });
});