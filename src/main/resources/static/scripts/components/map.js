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

// Simplified version of the previous loadWaymarkers function
async function loadWaymarkers() {
    const response = await fetch("/api/waymarkers");

    if(!response.ok) {
        throw new Error(`Waymarker request failed: ${response.status}`);
    }

    return await response.json();
}

// Reused marker creation logic from previous trail map to plot waymarkers
function plotWaymarkers(map, waymarkers) {

    // featureGroup
    const markers = L.featureGroup().addTo(map);

    waymarkers.forEach(waymarker => {
        const label = document.createElement("span");
        label.textContent = waymarker.name;

        L.marker([waymarker.latitude, waymarker.longitude], {
            title: waymarker.name}).bindTooltip(label, {
            direction: "top"
        }).addTo(markers);
    });

    if (markers.getLayers().length > 0) {
        map.fitBounds(markers.getBounds(), {
            padding: [50, 50],
            maxZoom: 17
        });
    }

    return markers;
}