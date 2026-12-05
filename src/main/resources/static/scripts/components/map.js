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

// Create a custom popup for a waymarker
function createWaymarkerPopup(waymarker) {
    const popup = document.createElement("div");
    popup.className = "waymarker-popup-card";

    const image = document.createElement("img");
    image.src = waymarker.imagePath || "/assets/images/placeholder.jpg";
    image.src = waymarker.imagePath || '/assets/waymarkers/placeholder.jpg';
    image.alt = waymarker.name;
    image.className = "waymarker-popup-thumbnail";

    const content = document.createElement("div");
    content.className = "waymarker-popup-content";

    const title = document.createElement("h3");
    title.className = "waymarker-popup-content";
    title.textContent = waymarker.name;

    const location = document.createElement("p");
    location.className = "waymarker-popup-location";
    location.textContent = waymarker.location;


    content.append(title, location);
    popup.append(image, content);

    return popup;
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

function plotWaymarkers(map, waymarkers) {

    const markers = L.featureGroup().addTo(map);

    waymarkers.forEach(waymarker => {
        // Create a popup for this waymarker
        const popup = createWaymarkerPopup(waymarker);

        const marker = L.marker([
            waymarker.latitude,
            waymarker.longitude
        ], {
            icon:createWaymarkerIcon(waymarker)
        }).bindPopup(popup, {
            className: "custom-waymarker-popup",
            closeButton: false,
            autoPan: false
        }).addTo(markers);


        // Popup appears temporarily on hover, and becomes selected when tapped/clicked
        let isSelected = false;

        // Disable the default click functionality
        marker.off('click');

        // Hover on mouseover
        marker.on('mouseover', () => {
            marker.openPopup();
        });
        marker.on('mouseout', () => {
            if (!isSelected) {
                marker.closePopup();
            }
        });

        // On click set selected flag
        marker.on('click', () => {
            isSelected = true;
            marker.openPopup();
        });

        marker.on('popupclose', () => {
            isSelected = false;
        });
    });

    if (markers.getLayers().length > 0) {
        map.fitBounds(markers.getBounds(), {
            padding: [50, 50],
            maxZoom: 17
        });
    }

    return markers;
}