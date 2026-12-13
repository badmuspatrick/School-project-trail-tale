// Shows the adult text or the Child Mode missions on the waymarker page.
//
// Child Mode is the same setting as the "Child Mode" button in the header (homeHeader.js):
// it is remembered in localStorage, so turning it on here also turns it on for the
// homepage, and the other way round.
// localStorage: https://developer.mozilla.org/en-US/docs/Web/API/Window/localStorage
// CustomEvent:  https://developer.mozilla.org/en-US/docs/Web/API/CustomEvent
const toggle = document.getElementById('child-version-toggle');
const adultVersion = document.getElementById('adult-version');
const childVersion = document.getElementById('child-version');
const headerChildButton = document.querySelector('.home-child-mode');
const CHILD_MODE_KEY = 'trailtales-child-mode'; // same key as homeHeader.js

function showVersion(childModeOn) {
    toggle.checked = childModeOn;
    adultVersion.hidden = childModeOn;
    childVersion.hidden = !childModeOn;
    // The body class lets waymarker.css restyle the page for children
    document.body.classList.toggle('child-mode', childModeOn);
}

function savedChildMode() {
    try {
        return localStorage.getItem(CHILD_MODE_KEY) === '1';
    } catch (error) {
        return false; // storage can be blocked, e.g. in some private browsing modes
    }
}

// The page's switch: let the header button do the work so both stay in step
toggle.addEventListener('change', () => {
    if (headerChildButton) {
        headerChildButton.click(); // homeHeader.js saves it and sends "trailtales:childmode"
    } else {
        showVersion(toggle.checked);
    }
});

// The header button (or the page's switch, through the header button) was pressed
document.addEventListener('trailtales:childmode', (event) => {
    showVersion(event.detail.enabled);
});

showVersion(savedChildMode());
