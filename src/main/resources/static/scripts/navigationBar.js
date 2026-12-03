// Opens/closes the navigation menu.
// Desktop: full-screen curtain menu. Tablet/mobile: hamburger dropdown.
// The visual difference is handled entirely in navigationBar.css.
(function () {
    const header = document.querySelector('.navigation-bar');
    const toggle = header && header.querySelector('.nav-toggle');
    if (!toggle) return;

    function isOpen() {
        return header.classList.contains('nav-open');
    }

    function setOpen(open) {
        header.classList.toggle('nav-open', open);
        document.body.classList.toggle('nav-locked', open);
        toggle.setAttribute('aria-expanded', String(open));
        toggle.setAttribute('aria-label', open ? 'Close navigation menu' : 'Open navigation menu');
    }

    toggle.addEventListener('click', function () {
        setOpen(!isOpen());
    });

    // Esc closes the menu, unless a dialog (waymarker / logout) is open on top of it
    document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape' && isOpen() && !document.querySelector('dialog[open]')) {
            setOpen(false);
            toggle.focus();
        }
    });

    // Close the menu when navigating away via a link
    header.querySelectorAll('nav a').forEach(function (link) {
        link.addEventListener('click', function () {
            setOpen(false);
        });
    });
})();
