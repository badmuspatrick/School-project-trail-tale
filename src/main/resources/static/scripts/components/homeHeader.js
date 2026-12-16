// Homepage header: mobile menu toggle, help dialog and Child Mode toggle.
(function () {
    const header = document.getElementById("home-header");
    if (!header) return;

    /* ---------- Mobile menu ---------- */
    const menuToggle = header.querySelector(".home-menu-toggle");

    function setMenu(open) {
        header.classList.toggle("is-menu-open", open);
        menuToggle.setAttribute("aria-expanded", String(open));
        menuToggle.setAttribute("aria-label", open ? "Close menu" : "Open menu");
    }

    menuToggle.addEventListener("click", function () {
        setMenu(!header.classList.contains("is-menu-open"));
    });

    /* ---------- "More" dropdown (desktop) ---------- */
    const more = header.querySelector(".home-more");
    const moreToggle = header.querySelector(".home-more-toggle");

    function setMore(open) {
        more.classList.toggle("is-open", open);
        moreToggle.setAttribute("aria-expanded", String(open));
    }

    moreToggle.addEventListener("click", function () {
        setMore(!more.classList.contains("is-open"));
    });

    document.addEventListener("click", function (event) {
        if (header.classList.contains("is-menu-open") && !header.contains(event.target)) setMenu(false);
        if (more.classList.contains("is-open") && !more.contains(event.target)) setMore(false);
    });

    document.addEventListener("keydown", function (event) {
        if (event.key === "Escape") {
            setMenu(false);
            setMore(false);
        }
    });

    /* ---------- Help dialog ---------- */
    header.querySelectorAll("[data-opens-dialog]").forEach(function (button) {
        button.addEventListener("click", function () {
            const dialog = document.getElementById(button.dataset.opensDialog);
            if (dialog) dialog.showModal();
            setMenu(false);
            setMore(false);
        });
    });

    header.querySelectorAll("[data-closes-dialog]").forEach(function (button) {
        button.addEventListener("click", function () {
            button.closest("dialog").close();
        });
    });

    /* ---------- Child Mode ---------- */
    // UI state only for now: adds a "child-mode" class to <body> and fires a
    // "trailtales:childmode" event so other components can adapt.
    const childButton = header.querySelector(".home-child-mode");
    const STORAGE_KEY = "trailtales-child-mode";

    function setChildMode(on) {
        childButton.setAttribute("aria-pressed", String(on));
        document.body.classList.toggle("child-mode", on);
        document.dispatchEvent(new CustomEvent("trailtales:childmode", { detail: { enabled: on } }));
        try { localStorage.setItem(STORAGE_KEY, on ? "1" : "0"); } catch (e) { /* storage unavailable */ }
    }

    let saved = false;
    try { saved = localStorage.getItem(STORAGE_KEY) === "1"; } catch (e) { /* storage unavailable */ }
    if (saved) setChildMode(true);

    childButton.addEventListener("click", function () {
        setChildMode(childButton.getAttribute("aria-pressed") !== "true");
    });
})();
