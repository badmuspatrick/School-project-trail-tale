// Opens/closes the navigation menu and the account dropdown.
// Menu - desktop: full-screen curtain menu. Tablet/mobile: hamburger dropdown.
// The visual difference is handled entirely in navigationBar.css.
(function () {
    const header = document.querySelector('.navigation-bar');
    if (!header) return;

    const toggle = header.querySelector('.nav-toggle');
    const account = header.querySelector('.account-dropdown');

    /* ---------- Account dropdown ---------- */

    function closeAccount() {
        if (account && account.open) account.open = false;
    }

    if (account) {
        const trigger = account.querySelector('summary');

        // Keep screen readers informed of the open/closed state
        account.addEventListener('toggle', function () {
            trigger.setAttribute('aria-expanded', String(account.open));
        });
        trigger.setAttribute('aria-expanded', 'false');

        // Click anywhere outside the dropdown closes it
        document.addEventListener('click', function (event) {
            if (account.open && !account.contains(event.target)) closeAccount();
        });

        // Buttons like "Log out" open their confirmation dialog and close the dropdown
        account.querySelectorAll('[data-opens-dialog]').forEach(function (button) {
            button.addEventListener('click', function () {
                closeAccount();
                const dialog = document.getElementById(button.dataset.opensDialog);
                if (dialog) dialog.showModal();
            });
        });
    }

    /* ---------- Main menu (curtain / hamburger) ---------- */

    function isMenuOpen() {
        return header.classList.contains('nav-open');
    }

    function setMenuOpen(open) {
        header.classList.toggle('nav-open', open);
        document.body.classList.toggle('nav-locked', open);
        toggle.setAttribute('aria-expanded', String(open));
        toggle.setAttribute('aria-label', open ? 'Close navigation menu' : 'Open navigation menu');
    }

    if (toggle) {
        toggle.addEventListener('click', function () {
            closeAccount();
            setMenuOpen(!isMenuOpen());
        });

        // Close the menu when navigating away via a link
        header.querySelectorAll('nav a').forEach(function (link) {
            link.addEventListener('click', function () {
                setMenuOpen(false);
            });
        });
    }

    // Esc closes the account dropdown first, then the menu.
    // Ignored while a dialog (waymarker / logout) is open - the dialog handles its own Esc.
    document.addEventListener('keydown', function (event) {
        if (event.key !== 'Escape' || document.querySelector('dialog[open]')) return;

        if (account && account.open) {
            closeAccount();
            account.querySelector('summary').focus();
        } else if (toggle && isMenuOpen()) {
            setMenuOpen(false);
            toggle.focus();
        }
    });
})();
