let activeRoute = null; // Store currently displayed Leaflet polyline
let routeRequestId = 0; // Prevent outdated API responses for the routes
let activeTrailTooltips = []; // Hold tooltips
let activeTrailMarkers = null;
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

// Create a custom popup for a waymarker
function createWaymarkerPopup(waymarker, map) {

    const items = [waymarker, ...waymarker.startingTrails];

    let currentIndex = 0;

    const popup = document.createElement("div");
    popup.className = "waymarker-popup-container";

    const card = document.createElement("div");
    card.className = "waymarker-popup-card";

    const image = document.createElement("img");
    image.src = waymarker.imagePath || "/assets/images/placeholder.jpg";
    image.src = waymarker.imagePath || '/assets/waymarkers/placeholder.jpg';
    image.alt = waymarker.name;
    image.className = "waymarker-popup-thumbnail";

    const content = document.createElement("div");
    content.className = "waymarker-popup-content";

    const title = document.createElement("h4");
    title.className = "waymarker-popup-title";
    title.textContent = waymarker.name;

    const location = document.createElement("p");
    location.className = "waymarker-popup-location";

    const pinType = document.createElement("span");
    pinType.className = "waymarker-popup-pin-type";

    const waymarkerCount = document.createElement("span");
    waymarkerCount.className = "waymarker-popup-count";

    // How far away the waymarker is, e.g. "About 350 m away" (filled in by renderDistance below)
    const distance = document.createElement("span");
    distance.className = "waymarker-popup-distance";
    // aria-live makes screen readers read the text out when it changes, e.g. when the distance arrives
    // Resource used: https://developer.mozilla.org/en-US/docs/Web/Accessibility/ARIA/Reference/Attributes/aria-live
    distance.setAttribute("aria-live", "polite");

    content.append(pinType, title, location, waymarkerCount, distance);
    card.append(image,content);
    popup.append(card);

    // Link to the full page for whichever item the card is showing
    const detailsLink = document.createElement("a");
    detailsLink.className = "popup-details-link";
    detailsLink.textContent = "View details";

    const startTrailButton = document.createElement("button");
    startTrailButton.type = "button";
    startTrailButton.className = "start-trail-button";
    startTrailButton.textContent = "Start trail";
    startTrailButton.hidden = true;

    // Wrap both detailsLink and startTrailButton into one div
    const actions = document.createElement("div");
    actions.className = "waymarker-popup-actions";
    popup.append(card);

    actions.append(detailsLink, startTrailButton);
    popup.append(actions);

    startTrailButton.addEventListener("click", async () => {
        const trailId = items[currentIndex].id;
        // Prevent a user repeatedly clicking it when the request is processing
        startTrailButton.disabled = true;

        try {
            const session = await startTrail(trailId);
            console.log("Trail started:", session);
            map.closePopup();
        } catch (error) {
            console.error("Failed to start trail:", error);
            showMapStatus(error.message);
        } finally {
            startTrailButton.disabled = false;
        }
    });

    const navigation = document.createElement("div");
    navigation.className = "popup-carousel-navigation";

    const previous = document.createElement("button");
    previous.type = "button";
    previous.textContent = "<";
    previous.setAttribute("aria-label", "previous item");

    const counter = document.createElement("span");

    const next = document.createElement("button");
    next.type = "button";
    next.textContent = ">";
    next.setAttribute("aria-label", "next-item");

    // Delegate route management to the correct function
    function updateTrailRoute() {
        // Prevent popup cards replacing or removing the route
        if (isFollowingTrail()) {
            return;
        }

        if(currentIndex === 0) {
            if (!isFollowingTrail()) {
                clearTrailRoute(map); // Clear if the user is not viewing popup or not following a trail
            }
        } else {
            const trail = items[currentIndex];

            // displayTrailRoute loads the route in the background and then gives back the
            // trail's total length. .then() runs our function once it has finished.
            // Resource used: https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Promise/then
            displayTrailRoute(map, trail.id).then(totalMetres => {
                // Nothing comes back if the route could not be drawn
                if (totalMetres !== undefined) {
                    // Remember it on the trail, so the card shows it straight away next time
                    trail.lengthInMetres = totalMetres;
                    renderItem();
                }
            });
        }
    }

    // Update the existing card when the selected item changes
    function renderItem() {
        const item = items[currentIndex];

        if(currentIndex === 0) {
            pinType.textContent = "Waymarker";
            pinType.dataset.type = "waymarker";
            waymarkerCount.hidden = true;
            // The backticks and ${...} put the id into the text, e.g. "/waymarkers/2"
            // Resource used: https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Template_literals
            detailsLink.href = `/waymarkers/${item.id}`;
        } else {
            pinType.textContent = "Trail";
            pinType.dataset.type = "trail";
            waymarkerCount.hidden = false;

            // e.g. "3 waymarkers", or "3 waymarkers · 240 m long" once the route has loaded
            let countText = `${item.waymarkerCount} waymarkers`;
            if (item.lengthInMetres !== undefined) {
                countText += ` · ${formatMetres(item.lengthInMetres)} long`;
            }
            waymarkerCount.textContent = countText;
            detailsLink.href = `/trail-details?id=${item.id}`; // e.g. "/trail-details?id=1"
        }

        image.src = item.imagePath || '/assets/waymarkers/placeholder.jpg';

        image.alt = item.name;
        title.textContent = item.name;
        location.textContent = item.location || '';

        counter.textContent = `${currentIndex + 1} of ${items.length}`;
        previous.disabled = currentIndex === 0;
        next.disabled = currentIndex === items.length - 1;

        startTrailButton.hidden = currentIndex === 0;

        renderDistance();
    }

    // Shows how far away the waymarker is, using the user's location from components/location.js
    // (locationStatus and latestUserPosition). Only shown on the waymarker card, not on trail cards.
    function renderDistance() {
        if (currentIndex !== 0) {
            distance.hidden = true;
            return;
        }

        if (locationStatus === "finding") {
            // Still waiting for the GPS. This changes to the distance once it is found,
            // because location.js sends "trailtales:location-changed" (see the listener below).
            distance.textContent = "Finding your location…";
            distance.dataset.state = "finding";
            distance.hidden = false;
        } else if (locationStatus === "found") {
            // distanceTo gives the straight-line distance in metres between two points on the map
            // Resource used: https://leafletjs.com/reference-1.9.4.html#latlng-distanceto
            const userPosition = L.latLng(latestUserPosition);
            const metres = userPosition.distanceTo([waymarker.latitude, waymarker.longitude]);

            distance.textContent = formatDistance(metres);
            distance.dataset.state = "found";
            distance.hidden = false;
        } else if (locationStatus === "unavailable") {
            // Location was blocked or could not be found. The rest of the popup still shows as normal.
            distance.textContent = "Location access is needed to show the distance";
            distance.dataset.state = "unavailable";
            distance.hidden = false;
        } else {
            // "not-asked": nothing to show yet
            distance.hidden = true;
        }
    }

    // Update the distance whenever the user's location changes (sent by components/location.js)
    document.addEventListener("trailtales:location-changed", renderDistance);

    previous.addEventListener("click", () => {
        if (currentIndex > 0) {
            currentIndex--;
            renderItem();
            updateTrailRoute();
        }
    });

    next.addEventListener("click", () => {
        if (currentIndex < items.length - 1) {
            currentIndex++;
            renderItem();
            updateTrailRoute();
        }
    });

    // Only show the carousel navigator menu when more than one item is available
    if (items.length > 1) {
        navigation.append(previous, counter, next);
        popup.append(navigation);
    }

    renderItem();

    // Reset the carousel back to waymarker on close
    popup.resetCarousel = function() {
        currentIndex = 0;
        renderItem();
    };

    // Show a trail's card instead of the waymarker's card.
    // Used when a trail is clicked in the browser panel (pages/homepage.js).
    // Like resetCarousel above, the function is stored on the popup element itself,
    // so other files can call it with popup.showTrail(trailId).
    // The loop starts at 1 because items[0] is the waymarker itself.
    popup.showTrail = function(trailId) {
        for (let i = 1; i < items.length; i++) {
            if (items[i].id === trailId) {
                currentIndex = i;
            }
        }
        renderItem();
    };

    return popup;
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

// ================ TRAIL ROUTES =================

// Removes previous route and cancels any pending route requests or tool tips
function clearTrailRoute(map) {
    clearMapStatus();
    routeRequestId++;

    if(activeRoute !== null) {
        map.removeLayer(activeRoute);
        activeRoute = null;
    }

    for (const tooltip of activeTrailTooltips) {
        map.removeLayer(tooltip);
    }
    activeTrailTooltips = [];

    if(activeTrailMarkers !== null) {
        map.removeLayer(activeTrailMarkers);
        activeTrailMarkers = null;
    }
}

// Resource for L.Polyline usage: https://leafletjs.com/reference-1.9.4.html#polyline
// Responsible for drawing lines for the trail route.
// Gives back the trail's total length in metres, or nothing if the route could not be drawn.
async function displayTrailRoute(map, trailId) {
    clearTrailRoute(map);

    const requestId = routeRequestId;

    try {
        const response = await fetch(`/api/trails/${trailId}/waymarkers`);

        if (!response.ok) {
            throw new Error(`Trail request failed: ${response.status}`);
        }

        const waymarkers = await response.json();

        // Stop old requests messing up / displaying incorrect routes
        if(requestId !== routeRequestId) {
            return;
        }

        // There has to be at least 2 waymarkers (incl the starting one)
        if (waymarkers.length < 2) {
            showMapStatus("This trail does not have enough waymarkers to display a route.");
            return;
        }

        const coordinates = [];

        for(const waymarker of waymarkers) {
            // Validate coordinates
            if (!Number.isFinite(waymarker.latitude) ||
                !Number.isFinite(waymarker.longitude) || Math.abs(waymarker.latitude) > 90 ||
                Math.abs(waymarker.longitude) > 180) {
                showMapStatus("This trail contains invalid waymarker coordinates.");
                return;
            }

            coordinates.push([
                waymarker.latitude,
                waymarker.longitude
            ]);
        }

        activeRoute = L.polyline(coordinates, {
            color: "#2564EB",
            weight: 4,
            opacity: 0.9,
            dashArray: "8, 6",
            interactive: false
        }).addTo(map);

        // Display waymarkers hidden by browser filters
        displayTrailWaymarkers(map, waymarkers);
        // Show labels for each waymarker on the trail
        displayTrailTooltips(map, waymarkers);

        // The trail's total length is the distances between each pair of waymarkers added together
        let totalMetres = 0;
        for (let i = 1; i < coordinates.length; i++) {
            totalMetres += L.latLng(coordinates[i - 1]).distanceTo(coordinates[i]);
        }
        return totalMetres;

    } catch(error) {
        console.error("Failed to display trail route:", error);

        if (requestId === routeRequestId) {
            clearTrailRoute(map);
            showMapStatus("Unable to display the trail route. Please try again.");
        }
    }
}

// Trail focusing for when a trail is activated
// Using methods from: https://leafletjs.com/reference-1.9.4.html#fitbounds-options
function focusOnTrailRoute(map) {
    if (activeRoute === null) {
        return;
    }

    const panel = document.getElementById("active-trail-panel");
    const isMobile = window.matchMedia("(max-width: 768px)").matches;

    const panelBounds = panel.getBoundingClientRect();
    const padding = 50;

    let paddingTopLeft = [padding, padding];
    let paddingBottomRight = [padding, padding];

    if (isMobile) {
        paddingBottomRight = [
            padding,
            panelBounds.height + padding
        ];
    } else {
        paddingTopLeft = [
            panelBounds.width + padding + 20,
            padding
        ];
    }

    map.fitBounds(activeRoute.getBounds(), {
        paddingTopLeft: paddingTopLeft,
        paddingBottomRight: paddingBottomRight,
        maxZoom: 18
    });
}

function isFollowingTrail() {
    return activeTrailSession !== null
        && !activeTrailSession.paused;
}

// Display tool tips for waymarkers on a trail when a trail is selected
function displayTrailTooltips(map, waymarkers) {
    for (let i = 0; i < waymarkers.length; i++) {
        const waymarker = waymarkers[i];

        const content = document.createElement("span");
        if (i === 0) {
            // START icon: 🟢
            content.textContent = `🟢 ${i + 1}. ${waymarker.name}`;
        } else if (i === waymarkers.length - 1) {
            // FINISH icon: 🏁
            content.textContent = `🏁 ${i + 1}. ${waymarker.name}`;
        } else {
            content.textContent = `${i+1}. ${waymarker.name}`;
        }

        // For every waymarker after the first, add the straight-line distance from the
        // previous waymarker on the trail, e.g. "2. Duck Pond · 120 m"
        // Resource used: https://leafletjs.com/reference-1.9.4.html#latlng-distanceto
        if (i > 0) {
            const previous = waymarkers[i - 1];
            const previousPosition = L.latLng(previous.latitude, previous.longitude);
            const legInMetres = previousPosition.distanceTo([waymarker.latitude, waymarker.longitude]);

            content.textContent += ` · ${formatMetres(legInMetres)}`;
        }

        const tooltip = L.tooltip({
            permanent: true,
            direction: "bottom",
            offset: [0, 5],
            className: "trail-waymarker-tooltip",
            interactive: false,
            opacity: 1
        }).setLatLng([
            waymarker.latitude,
            waymarker.longitude
        ]).setContent(content).addTo(map);

        activeTrailTooltips.push(tooltip);
    }
}

// Temporarily display waymarkers that belong to the selected trail
// ... that are currently hidden by the browser filters
// It only plots waymarkers that are not already visible
function displayTrailWaymarkers(map, waymarkers) {
    const visibleWaymarkerIds = new Set();

    map.eachLayer(layer => {
        if(layer instanceof L.Marker && layer.options.waymarkerId !== undefined) {
            visibleWaymarkerIds.add(layer.options.waymarkerId);
        }
    });

    activeTrailMarkers = L.layerGroup().addTo(map);

    for (const waymarker of waymarkers) {
        // Avoid duplicating waymarker pins
        if (!visibleWaymarkerIds.has(waymarker.id)) {
            L.marker([
                waymarker.latitude,
                waymarker.longitude
            ], {
                icon: new L.Icon.Default(),
                interactive: false,
                keyboard: false
            }).addTo(activeTrailMarkers);
        }
    }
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
