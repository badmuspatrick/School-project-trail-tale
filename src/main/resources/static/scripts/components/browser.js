// Homepage browser panel: search, Trails/Waymarkers toggles, filters and results list.
//
// Data: GET /api/trails                     -> [{ id, name, location, waymarkerCount, imagePath }]
//       GET /api/trails/{id}/waymarkers     -> [{ id, name, description, latitude, longitude, imagePath, trailOrder }]
//
// Fires "trailtales:browser-results" on document with { detail: { items } } every time the
// list changes, so the map component can stay in sync (see pages/homepage.js).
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

        waymarkersLoading = Promise.all(trails.map(trail =>
            fetchJson(`/api/trails/${trail.id}/waymarkers`)
                .then(list => list.map(w => ({ ...w, trail })))
                .catch(error => {
                    console.error(`Failed to load waymarkers for trail ${trail.id}:`, error);
                    return [];
                })
        )).then(lists => {
            waymarkers = lists.flat();
            return waymarkers;
        });
        return waymarkersLoading;
    }

    function fillLocations() {
        const locations = [...new Set(trails.map(t => t.location).filter(Boolean))].sort();
        locations.forEach(location => locationSelect.add(new Option(location, location)));
    }

    /* ---------- Filtering ---------- */

    function matches(item, query, location) {
        const trail = item.type === "trail" ? item.data : item.data.trail;
        if (location && trail.location !== location) return false;
        if (!query) return true;

        const text = [item.data.name, item.data.description, trail.name, trail.location]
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
            metaText.textContent = `Waymarker • ${data.trail.name}`;
        }
        meta.append(metaText);

        body.append(title, meta);
        link.append(thumb, body, svg("chevron", "browser-chevron"));

        link.addEventListener("mouseenter", () => announce("trailtales:browser-hover", item));
        link.addEventListener("focus", () => announce("trailtales:browser-hover", item));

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
            status.textContent = "Loading waymarkers…";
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
