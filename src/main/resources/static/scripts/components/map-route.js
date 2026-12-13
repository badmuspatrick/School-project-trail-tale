let activeRoute = null;
let routeRequestId = 0;
let activeTrailTooltips = [];
let activeTrailMarkers = null;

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

        // A trail must contain at least one waymarker
        if (waymarkers.length === 0) {
            showMapStatus("This trail does not contain any waymarkers.");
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

        // A single-waymarker trail has no connecting route
        // but its waymarker should still be displayed
        if (waymarkers.length === 1) {

            displayTrailWaymarkers(map, waymarkers);
            displayTrailTooltips(map, waymarkers);

            return 0;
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
    // Allows a single waymarker to be focused as well as a polyline
    let bounds;

    if (activeRoute !== null) {
        bounds = activeRoute.getBounds();
    } else if (activeTrailMarkers !== null) {
        bounds = L.latLngBounds([]);
        activeTrailMarkers.eachLayer(marker => {
            bounds.extend(marker.getLatLng());
        });
    } else {
        return;
    }
    if (!bounds.isValid()) {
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

    map.fitBounds(bounds, {
        paddingTopLeft: paddingTopLeft,
        paddingBottomRight: paddingBottomRight,
        maxZoom: 18
    });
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

