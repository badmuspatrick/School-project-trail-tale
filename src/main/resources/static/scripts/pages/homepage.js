// Latest results from the browse panel (components/browser.js). Kept so they can be applied
// once the map has finished loading, if the panel reports its results first.
let latestBrowserItems = null;
let showBrowserResultsOnMap = null;

document.addEventListener("trailtales:browser-results", event => {
    latestBrowserItems = event.detail.items;
    if (showBrowserResultsOnMap) showBrowserResultsOnMap(latestBrowserItems);
});

// Builds the waymarkers the map should show for the browse panel results.
// - A waymarker result shows its own pin.
// - A trail result shows the pin where that trail starts.
// Each waymarker only keeps the starting trails that are in the results, so with Trails switched
// off the pins are plain waymarker pins (blue, no trail cards in the popup).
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
    };
}

async function initialiseHomepage() {
    const map = initialiseMap();

    try {
        const waymarkers = await loadWaymarkers();

        const markers = plotWaymarkers(map, waymarkers);

        showBrowserResultsOnMap = createBrowserSync(map, markers, waymarkers);
        if (latestBrowserItems) showBrowserResultsOnMap(latestBrowserItems);

    } catch (error) {
        console.error('Failed to load waymarkers:', error);
    }
}

initialiseHomepage();
