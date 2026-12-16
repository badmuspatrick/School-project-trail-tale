// Create a custom popup for a waymarker
function createWaymarkerPopup(waymarker, map) {

    const items = [waymarker, ...waymarker.startingTrails];

    let currentIndex = 0;

    const popup = document.createElement("div");
    popup.className = "waymarker-popup-container";

    const card = document.createElement("div");
    card.className = "waymarker-popup-card";

    const image = document.createElement("img");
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
            clearTrailRoute(map); // Clear if the user is not viewing popup or not following a trail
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
    // AI-GENERATED (Claude Code, Claude Opus 5.5): the renderDistance function and its location-changed listener.
    // Code review by Patrick:
    // - I checked that it is called from renderItem and by the event from location.js.
    // - I tested it by selecting a waymarker with location allowed and with it blocked.
    // - Error handling: it shows a message while finding the location or if it's blocked, and stays hidden on trail cards.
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