// The map and the pins currently shown on it (set in initialiseHomepage and createBrowserSync)
let homepageMap = null;
let currentMarkers = null;

// Latest results from the browse panel (components/browser.js). Kept so they can be applied
// once the map has finished loading, if the panel reports its results first.
let latestBrowserItems = null;
let showBrowserResultsOnMap = null;

document.addEventListener("trailtales:browser-results", event => {
    latestBrowserItems = event.detail.items;

    if (isFollowingTrail()) {
        return;
    }

    if (showBrowserResultsOnMap) {
        showBrowserResultsOnMap(latestBrowserItems);
    }
});

// Builds the waymarkers the map should show for the browse panel results.
// - A waymarker result shows its own pin.
// - A trail result shows the pin where that trail starts.
// Each waymarker only keeps the starting trails that are in the results, so with Trails switched
// off the pins are plain waymarker pins (blue, no trail cards in the popup).
// AI-GENERATED (Claude Code, Claude Opus 5.5): getWaymarkersForResults and createBrowserSync, which keep the
// map pins matched to the browse results and only redraw them when they change.
// Code review by Patrick:
// - I checked that createBrowserSync is called once in initialiseHomepage, and that the function it returns
//   runs each time browser.js sends browser-results.
// - I tested that the pins change when I search and when I switch Trails and Waymarkers on and off.
// - Error handling: results that arrive before the map is ready are kept and used once it has loaded.
// - I found that if the waymarkers fail to load, the error only goes to the console and the user sees no message.
function getWaymarkersForResults(items, waymarkers) {
    const waymarkerIds = new Set();
    const trailIds = new Set();

    items.forEach(({ type, data }) => {
        if (type === "waymarker") {
            waymarkerIds.add(data.id);
        } else {
            trailIds.add(data.id);
        }
    });

    return waymarkers
        .map(waymarker => ({
            ...waymarker,
            startingTrails: waymarker.startingTrails.filter(trail => trailIds.has(trail.id))
        }))
        .filter(waymarker => waymarkerIds.has(waymarker.id) || waymarker.startingTrails.length > 0);
}

// Redraws the pins (using plotWaymarkers from components/map.js) whenever the results change
function createBrowserSync(map, initialMarkers, waymarkers) {
    let markers = initialMarkers;
    let previousKey = null;

    return function (items) {
        const visibleWaymarkers = getWaymarkersForResults(items, waymarkers);

        // Only redraw when the pins or their trails change, not on every re-render
        const key = visibleWaymarkers
            .map(waymarker => `${waymarker.id}:${waymarker.startingTrails.map(trail => trail.id).join("+")}`)
            .join(",");
        if (key === previousKey) return;
        previousKey = key;

        clearTrailRoute(map); // Clear the selected trail when the browser reuilds the marker layer
        map.removeLayer(markers);
        markers = plotWaymarkers(map, visibleWaymarkers); // also zooms to fit the new pins
        currentMarkers = markers;
    };
}

async function initialiseTrailSession() {
    try {
        await loadTrailSession();

        announceTrailSession();

        console.log("Restored trail session:", activeTrailSession);
    } catch (error) {
        console.error("Failed  to restore trail session:", error);
    }
}


async function renderActiveTrail(session) {
    if(homepageMap === null) {
        return;
    }

    const map = homepageMap;

    map.closePopup();

    clearTrailRoute(map);

    // remove normal exploration markers
    if (currentMarkers !== null) {
        map.removeLayer(currentMarkers);
    }

    await displayTrailRoute(map, session.trailId);

    focusOnTrailRoute(map);
}

// Revert back to the normal exploration map when closing active trail
function restoreExplorationMap() {
    if (homepageMap === null) {
        return;
    }

    clearTrailRoute(homepageMap);

    if (currentMarkers !== null) {
        currentMarkers.addTo(homepageMap);

        if(currentMarkers.getLayers().length > 0) {
            homepageMap.fitBounds(currentMarkers.getBounds(), {
                padding: [50, 50],
                maxZoom: 17
            });
        }
    }

    if (latestBrowserItems && showBrowserResultsOnMap) {
        showBrowserResultsOnMap(latestBrowserItems);
    }
}

function updateTrailMode(session) {

    const browser = document.getElementById("trail-browser");
    const panel = document.getElementById("active-trail-panel");
    const homepage = document.getElementById("homepage");

    const isActive = session !== null;

    browser.hidden = isActive;
    panel.hidden = !isActive;

    homepage.classList.toggle("trail-mode-active", isActive);

    if (isActive) {
        document.getElementById("active-trail-instruction")
            .textContent = "Scan the first waymarker to begin.";
    }
}

document.addEventListener("trailtales:session-changed", async event => {
    const session = event.detail.session;
    const wasFollowingTrail = document.getElementById("homepage")
        .classList.contains("trail-mode-active");

    updateTrailMode(session);

    if (session !== null) {
        await renderActiveTrailPanel(session);

        // Do not render an outdated session after cancellation
        if (activeTrailSession !== session) {
            return;
        }

        await renderActiveTrail(session);
    } else if (wasFollowingTrail) {
        restoreExplorationMap();
    }
});

async function initialiseHomepage() {
    const map = initialiseMap();

    // Set up the "Show my location" button (components/location.js)
    initialiseLocation(map);
    initialiseActiveTrailHandle();
    initialiseCancelTrail();

    try {
        const waymarkers = await loadWaymarkers();

        const markers = plotWaymarkers(map, waymarkers);

        homepageMap = map;
        currentMarkers = markers;

        showBrowserResultsOnMap = createBrowserSync(map, markers, waymarkers);
        if (latestBrowserItems) showBrowserResultsOnMap(latestBrowserItems);

        // Only restore sessions for authenticated users
        if (document.getElementById("browser-collection")) {
            await initialiseTrailSession();
        }

    } catch (error) {
        console.error('Failed to load waymarkers:', error);
    }
}

initialiseHomepage();

// ---------- Story 83: selecting an item in the browser focuses on its pin in the map ----------

// components/browser.js sends this event (a "CustomEvent") when a result is clicked
// (or chosen with the Enter key). event.detail holds the clicked item, for example:
//   { type: "trail", data: { id: 1, name: "Bute Trail", ... } }
// Resources used:
//   https://developer.mozilla.org/en-US/docs/Web/API/CustomEvent
//   https://developer.mozilla.org/en-US/docs/Web/Events/Creating_and_triggering_events
// "event => { ... }" is an arrow function, a shorter way to write function (event) { ... }
//   https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Functions/Arrow_functions
document.addEventListener("trailtales:browser-select", event => {
    focusOnPin(event.detail);
});

// Finds the pin for a browser result:
// - a waymarker result uses its own pin
// - a trail result uses the pin where that trail starts
function findPinForItem(item) {
    let foundPin = null;

    // eachLayer is a Leaflet method that runs the function once for every pin in the group
    // Resource used: https://leafletjs.com/reference-1.9.4.html#layergroup-eachlayer
    currentMarkers.eachLayer(marker => {
        // The waymarker we stored on the pin in plotWaymarkers (components/map.js)
        const waymarker = marker.waymarker;

        if (item.type === "waymarker" && waymarker.id === item.data.id) {
            foundPin = marker;
        }

        if (item.type === "trail") {
            // for...of goes through each trail in the list, one at a time
            // Resource used: https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Statements/for...of
            for (const trail of waymarker.startingTrails) {
                if (trail.id === item.data.id) {
                    foundPin = marker;
                }
            }
        }
    });

    return foundPin;
}

// Moves the map to the pin and opens its popup
function focusOnPin(item) {
    // The map may still be loading
    if (homepageMap === null || currentMarkers === null) {
        return;
    }

    const pin = findPinForItem(item);

    if (pin === null) {
        return;
    }

    // Leaflet methods used here:
    // - getLatLng() gets the pin's position (latitude and longitude)
    //   https://leafletjs.com/reference-1.9.4.html#marker-getlatlng
    // - flyTo() moves the map there with an animation.
    //   16 is the zoom level (higher means closer) and duration is in seconds.
    //   https://leafletjs.com/reference-1.9.4.html#map-flyto
    // - openPopup() opens the pin's information card
    //   https://leafletjs.com/reference-1.9.4.html#layer-openpopup
    homepageMap.flyTo(pin.getLatLng(), 16, { duration: 0.5 });
    pin.openPopup();

    // Ask for the user's location so the popup can show the distance (components/location.js)
    requestLocationForDistance();

    // For a trail, show the trail's card in the popup (instead of the waymarker's card),
    // so "View details" opens the trail's page.
    // getPopup() gets the pin's Leaflet popup, and getContent() gets the HTML element we
    // built for it in createWaymarkerPopup (components/map.js), which has showTrail().
    // Resources used:
    //   https://leafletjs.com/reference-1.9.4.html#layer-getpopup
    //   https://leafletjs.com/reference-1.9.4.html#popup-getcontent
    if (item.type === "trail") {
        const popup = pin.getPopup().getContent();
        popup.showTrail(item.data.id);
    }
}
