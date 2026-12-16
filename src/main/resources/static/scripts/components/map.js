let mapStatusTimeout = null;

// =========== Map Initialisation ============

// Resource used to learn the Leaflet map methods and options: https://leafletjs.com/reference-1.9.4.html#marker
function initialiseMap() {
    const map = L.map("trail-map",{
        zoomControl: false
    }).setView([51.4816, -3.1791], 13);

    // Loads the actual map/tile from openstreetmap
    L.tileLayer("http://tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution:
            '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(map);

    L.control.zoom({
        position: 'bottomright'
    }).addTo(map);

    initialiseMapKey();

    return map;
}

// ============== WAYMARKERS ===============

// Simplified version of the previous loadWaymarkers function
async function loadWaymarkers() {
    const response = await fetch("/api/waymarkers");

    if(!response.ok) {
        throw new Error(`Waymarker request failed: ${response.status}`);
    }

    return await response.json();
}

// Turns a distance in metres into short text:
// - under 1 km it is shown in metres, e.g. "350 m"
// - otherwise in kilometres to one decimal place, e.g. "2.4 km"
// Used for the distance to a waymarker (formatDistance below) and between waymarkers on a trail.
function formatMetres(metres) {
    // Round to the nearest 10 m, because GPS positions are not exact enough to show more
    const roundedMetres = Math.round(metres / 10) * 10;

    if (roundedMetres < 1000) {
        return `${roundedMetres} m`;
    }

    // toFixed(1) keeps one decimal place, e.g. 2.4
    // Resource used: https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Number/toFixed
    const kilometres = (metres / 1000).toFixed(1);
    return `${kilometres} km`;
}

// Turns the distance from the user to a waymarker into friendly text,
// e.g. "About 350 m away" or "About 2.4 km away"
function formatDistance(metres) {
    // Standing right next to it (this would round to 0 m)
    if (metres < 5) {
        return "Less than 10 m away";
    }

    return `About ${formatMetres(metres)} away`;
}

// Responsible for creating either the blue (Waymarker) or red (trail) icon
function createWaymarkerIcon(waymarker) {
    const trailCount = waymarker.startingTrails.length;

    // Display default blue pin if no trails start at the waymarker
    if(trailCount === 0) {
        return new L.Icon.Default();
    }

    // Display red pin (with number of trails)
    return L.divIcon({
        className: "trail-start-icon",
        // CHATGPT: Used to generate a trail map pin graphic, which I then vectorised into an SVG.
        html: `<img src="/assets/icons/trail-map-pin.svg" alt=""><span>${trailCount}</span>`,
        iconSize: [32, 42],
        iconAnchor: [16, 42],
        popupAnchor: [0, -42]
    });
}

// ================ WAYMARKER PLOTTING ==================

function plotWaymarkers(map, waymarkers) {

    const markers = L.featureGroup().addTo(map);

    waymarkers.forEach(waymarker => {
        // Create a popup for this waymarker
        const popup = createWaymarkerPopup(waymarker, map);

        const marker = L.marker([
            waymarker.latitude,
            waymarker.longitude
        ], {
            icon:createWaymarkerIcon(waymarker),
            waymarkerId: waymarker.id
        }).bindPopup(popup, {
            className: "custom-waymarker-popup",
            closeButton: false,
            autoPan: false
        }).addTo(markers);

        // Remember which waymarker this pin belongs to, so the browser panel can find it later.
        // A Leaflet marker is a normal JavaScript object, so we can add our own property to it.
        marker.waymarker = waymarker;

        // CHATGPT method level implementation (hover and click behaviour).
        // PROMPT: When hovering I expect the popup to stay when I move my mouse up, but my logic currently
        // ...requires you to click to make the popup toggle the isSelected flag. How would you adjust this?
        let isSelected = false;
        let closeTimeout;

        marker.off("click");

        // Allow time for the cursor to move between the pin and popup
        function scheduleClose() {
            clearTimeout(closeTimeout);

            closeTimeout = setTimeout(() => {
                if (!isSelected) {
                    marker.closePopup();
                }
            }, 250);
        }

        // Display the popup when hovering
        marker.on("mouseover", () => {
            clearTimeout(closeTimeout);
            animateWaymarker(marker);
            marker.openPopup();
        });

        // Delay closing so the user can move towards the popup
        marker.on("mouseout", () => {
            scheduleClose();
        });

        // Keep popup open while interacting with it
        popup.addEventListener("mouseenter", () => {
            clearTimeout(closeTimeout);
        });

        // Make interaction with popup count as selection
        popup.addEventListener("click", () => {
            clearTimeout(closeTimeout);
            animateWaymarker(marker);
            isSelected = true;
        })

        // Close when the mouse leaves, unless it was clicked (selected)
        popup.addEventListener("mouseleave", () => {
            scheduleClose();
        })

        // Set isSelected flag to keep it open if clicked or tapped
        marker.on("click", () => {
            clearTimeout(closeTimeout);
            isSelected = true;
            animateWaymarker(marker);
            marker.openPopup();

            // Ask for the user's location so the popup can show the distance (components/location.js)
            requestLocationForDistance();
        });

        // Reset selection if closed
        marker.on("popupclose", () => {
            clearTimeout(closeTimeout);
            isSelected = false;
            if (!isFollowingTrail()) {
                clearTrailRoute(map);
            }
            stopWaymarkerAnimation(marker);
            popup.resetCarousel();
        })
    });

    if (markers.getLayers().length > 0) {
        map.fitBounds(markers.getBounds(), {
            padding: [50, 50],
            maxZoom: 17
        });
    }

    return markers;
}

function isFollowingTrail() {
    return activeTrailSession !== null;
}

// ================= ANIMATIONS ==================

function animateWaymarker(marker) {
    marker.getElement()?.classList.add("waymarker-bouncing");
}

function stopWaymarkerAnimation(marker) {
    marker.getElement()?.classList.remove("waymarker-bouncing");
}

// ================ MAP STATUS ===================

// Display temporary feedback when a map operation fails
function showMapStatus(message) {
    const status = document.getElementById("map-status");

    if (!status) {
        return;
    }

    clearTimeout(mapStatusTimeout);

    status.textContent = message;

    mapStatusTimeout = setTimeout(() => {
        status.textContent = "";
    }, 5000); // 5 seconds
}

// Remove feedback when it is no longer relevant
function clearMapStatus() {
    clearTimeout(mapStatusTimeout);

    const status = document.getElementById("map-status");

    if (status) {
        status.textContent = "";
    }
}

// ==================== MAP LEGEND =========================
function initialiseMapKey() {
    const toggle = document.getElementById("map-key-toggle");
    const panel = document.getElementById("map-key-panel");
    const waymarkerIcon = document.getElementById("map-key-waymarker-icon");

    if(!toggle || !panel) {
        return;
    }

    // Because we dont have an actual image for the default waymarker icon we have to create one
    if (waymarkerIcon) {
        waymarkerIcon.src = new L.Icon.Default().createIcon().src;
    }

    toggle.addEventListener("click", () => {
        panel.hidden = !panel.hidden;

        toggle.setAttribute("aria-expanded", String(!panel.hiddenn));
    });
    L.DomEvent.disableClickPropagation(toggle.parentElement);
    L.DomEvent.disableScrollPropagation(toggle.parentElement);
}
