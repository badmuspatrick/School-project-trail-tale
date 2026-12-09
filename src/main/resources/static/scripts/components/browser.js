// Homepage browser panel: search, Trails/Waymarkers toggles, filters and results list.
//
// Data: GET /api/trails     -> [{ id, name, location, waymarkerCount, imagePath }]
//       GET /api/waymarkers  -> [{ id, name, description, latitude, longitude, imagePath, location, startingTrails }]
//
// Waymarkers come from /api/waymarkers in one request. Each waymarker appears once there, even
// when it belongs to several trails (loading them per trail used to list shared waymarkers twice).
//
// Fires "trailtales:browser-results" on document with { detail: { items } } every time the
// list changes, "trailtales:browser-hover" when a result is hovered or focused, and
// "trailtales:browser-select" when a result is clicked, so other components can stay in sync.
// pages/homepage.js uses the results to show matching map pins, and moves the map to the
// clicked result's pin.
(function () {
    const browser = document.getElementById("trail-browser");
    if (!browser) return;

    const searchInput = document.getElementById("browser-search-input");
    const clearButton = document.getElementById("browser-search-clear");
    const showTrails = document.getElementById("browser-show-trails");
    const showWaymarkers = document.getElementById("browser-show-waymarkers");
    const locationSelect = document.getElementById("browser-location");
    const resultCount = document.getElementById("browser-result-count");
    const resultList = document.getElementById("browser-result-list");
    const status = document.getElementById("browser-status");
    const handle = browser.querySelector(".browser-handle");

    let trails = [];
    let waymarkers = null; // loaded the first time the Waymarkers toggle is switched on
    let waymarkersLoading = null;
    let waymarkersFailed = false;

    const ICONS = {
        trail: '<circle cx="6" cy="18" r="2.2"/><circle cx="18" cy="6" r="2.2"/>' +
               '<path d="M7.8 16.5 11 12.5c.8-1 2.2-1 3 0l.4.5c.8 1 2.2 1 3-.1L18 8.3"/>',
        waymarker: '<path d="M12 21s-6.5-5.6-6.5-11a6.5 6.5 0 0 1 13 0c0 5.4-6.5 11-6.5 11z"/>' +
                   '<circle cx="12" cy="10" r="2.4"/>',
        chevron: '<path d="m9 6 6 6-6 6"/>',
        tree: '<path d="M12 3 6 12h3l-4 6h6v3h2v-3h6l-4-6h3z"/>'
    };

    function svg(name, className) {
        const el = document.createElementNS("http://www.w3.org/2000/svg", "svg");
        el.setAttribute("viewBox", "0 0 24 24");
        el.setAttribute("aria-hidden", "true");
        el.setAttribute("focusable", "false");
        el.setAttribute("class", className);
        el.innerHTML = ICONS[name];
        return el;
    }

    async function fetchJson(url) {
        const response = await fetch(url);
        if (!response.ok) throw new Error(`${url} failed: ${response.status}`);
        return response.json();
    }

    /* ---------- Loading ---------- */

    async function loadTrails() {
        try {
            trails = await fetchJson("/api/trails");
            fillLocations();
            render();
        } catch (error) {
            console.error("Failed to load trails:", error);
            status.textContent = "We couldn't load the trails. Please try again.";
        }
    }

    function loadWaymarkers() {
        if (waymarkers) return Promise.resolve(waymarkers);
        if (waymarkersLoading) return waymarkersLoading;

        waymarkersFailed = false;
        waymarkersLoading = fetchJson("/api/waymarkers")
            .then(list => {
                waymarkers = list;
                return waymarkers;
            })
            .catch(error => {
                console.error("Failed to load waymarkers:", error);
                waymarkersFailed = true;
                return [];
            })
            .finally(() => {
                // Allow another attempt next time the toggle is switched on if this one failed
                waymarkersLoading = null;
            });
        return waymarkersLoading;
    }

    function fillLocations() {
        const locations = [...new Set(trails.map(t => t.location).filter(Boolean))].sort();
        locations.forEach(location => locationSelect.add(new Option(location, location)));
    }

    /* ---------- Filtering ---------- */

    function matches(item, query, location) {
        const { type, data } = item;

        // Trails have "Cardiff, Wales"; waymarkers have the fuller "St Fagans, Cardiff, Wales",
        // so a waymarker matches when its location contains the chosen one.
        if (location) {
            const itemLocation = data.location || "";
            const inLocation = type === "trail" ? itemLocation === location : itemLocation.includes(location);
            if (!inLocation) return false;
        }
        if (!query) return true;

        const trailNames = type === "waymarker" ? (data.startingTrails || []).map(t => t.name) : [];
        const text = [data.name, data.description, data.location, ...trailNames]
            .filter(Boolean).join(" ").toLowerCase();
        return text.includes(query);
    }

    function currentItems() {
        const query = searchInput.value.trim().toLowerCase();
        const location = locationSelect.value;

        const items = [];
        if (showTrails.checked) trails.forEach(t => items.push({ type: "trail", data: t }));
        if (showWaymarkers.checked && waymarkers) waymarkers.forEach(w => items.push({ type: "waymarker", data: w }));
        return items.filter(item => matches(item, query, location));
    }

    /* ---------- Rendering ---------- */

    function buildItem(item) {
        const { type, data } = item;
        const li = document.createElement("li");
        const link = document.createElement("a");
        link.className = "browser-result";
        link.href = type === "trail"
            ? `trail-details?${new URLSearchParams({ id: data.id })}`
            : `waymarkers/${encodeURIComponent(data.id)}`;
        link.dataset.type = type;
        link.dataset.id = data.id;

        const thumb = document.createElement("span");
        thumb.className = `browser-thumb browser-thumb-${type}`;
        thumb.append(svg(type === "trail" ? "tree" : "waymarker", "browser-thumb-icon"));
        if (data.imagePath) {
            // The icon stays underneath as the placeholder until the image loads,
            // and is shown again if the image is missing or fails to load.
            const img = document.createElement("img");
            img.className = "browser-thumb-img";
            img.src = data.imagePath;
            img.alt = "";
            img.loading = "lazy";
            img.decoding = "async";
            img.addEventListener("error", () => img.remove());
            thumb.append(img);
        }

        const body = document.createElement("span");
        body.className = "browser-result-body";

        const title = document.createElement("span");
        title.className = "browser-result-title";
        title.textContent = data.name;

        const meta = document.createElement("span");
        meta.className = "browser-result-meta";
        meta.append(svg(type, "browser-meta-icon"));

        const metaText = document.createElement("span");
        if (type === "trail") {
            const parts = [`${data.waymarkerCount} waymarker${data.waymarkerCount === 1 ? "" : "s"}`];
            if (data.distanceKm != null) parts.push(`${data.distanceKm} km`);
            metaText.textContent = parts.join(" • ");
        } else {
            metaText.textContent = data.location ? `Waymarker • ${data.location}` : "Waymarker";
        }
        meta.append(metaText);

        body.append(title, meta);
        link.append(thumb, body, svg("chevron", "browser-chevron"));

        link.addEventListener("mouseenter", () => announce("trailtales:browser-hover", item));
        link.addEventListener("focus", () => announce("trailtales:browser-hover", item));

        // Clicking a result shows it on the map instead of opening its page.
        // The page can still be opened from the "View details" link in the map popup.
        // Pressing Enter on a result also counts as a click, so keyboard users get the same behaviour.
        link.addEventListener("click", event => {
            // A link normally opens its page when clicked. preventDefault() stops that,
            // so we stay on the homepage.
            // Resource used: https://developer.mozilla.org/en-US/docs/Web/API/Event/preventDefault
            event.preventDefault();

            // Send a "browser-select" message with the clicked item. pages/homepage.js listens for it.
            // (announce() is defined below and uses a CustomEvent to send the message.)
            // Resource used: https://developer.mozilla.org/en-US/docs/Web/Events/Creating_and_triggering_events
            announce("trailtales:browser-select", item);

            // On mobile, close the bottom sheet so the map can be seen.
            // aria-expanded and aria-label tell screen readers that the panel is now closed.
            // Resource used: https://developer.mozilla.org/en-US/docs/Web/Accessibility/ARIA/Reference/Attributes/aria-expanded
            browser.classList.remove("is-expanded");
            handle.setAttribute("aria-expanded", "false");
            handle.setAttribute("aria-label", "Expand panel");
        });

        li.append(link);
        return li;
    }

    function announce(name, detail) {
        document.dispatchEvent(new CustomEvent(name, { detail }));
    }

    function render() {
        if (!showTrails.checked && !showWaymarkers.checked) {
            resultList.replaceChildren();
            resultCount.textContent = "0";
            status.textContent = "Choose Trails or Waymarkers to see results.";
            announce("trailtales:browser-results", { items: [] });
            return;
        }

        const items = currentItems();
        resultList.replaceChildren(...items.map(buildItem));
        resultCount.textContent = String(items.length);

        if (showWaymarkers.checked && !waymarkers) {
            status.textContent = waymarkersFailed
                ? "We couldn't load the waymarkers. Switch Waymarkers off and on to try again."
                : "Loading waymarkers…";
        } else if (items.length === 0) {
            status.textContent = trails.length === 0
                ? "No trails are available right now."
                : "No results match your search.";
        } else {
            status.textContent = "";
        }

        announce("trailtales:browser-results", { items });
    }

    /* ---------- Events ---------- */

    searchInput.addEventListener("input", () => {
        clearButton.hidden = searchInput.value === "";
        render();
    });

    clearButton.addEventListener("click", () => {
        searchInput.value = "";
        clearButton.hidden = true;
        searchInput.focus();
        render();
    });

    [showTrails, locationSelect].forEach(el => el.addEventListener("change", render));

    showWaymarkers.addEventListener("change", () => {
        render();
        if (showWaymarkers.checked && !waymarkers) loadWaymarkers().then(render);
    });

    // Mobile bottom sheet: tap the handle to expand/collapse
    handle.addEventListener("click", () => {
        const expanded = browser.classList.toggle("is-expanded");
        handle.setAttribute("aria-expanded", String(expanded));
        handle.setAttribute("aria-label", expanded ? "Collapse panel" : "Expand panel");
    });

    loadTrails();
})();
