async function loadWaymarkers(id) {
    try {
        const response = await fetch('/api/trails/' + id + '/waymarkers');

        if (!response.ok) {
            throw new Error('Waymarker request failed: ' + response.status);
        }

        return await response.json();
    } catch (error) {
        console.error(error);
        status.textContent = 'We couldn’t load the waymarkers. Please try again.';
    }
}


async function initialiseMap(id) {

    const currentWaymarkerId = Number(
        document.getElementById('trail-map').dataset.waymarkerId
    );

    console.log("Current waymarker ID:", currentWaymarkerId);

    const status = document.getElementById('trail-map-message');

    // Load waymarkers from Gak's loadWaymarkers fucntion
    const waymarkers = await loadWaymarkers(id);

    if(!waymarkers) {
        showMapPlaceholder("Unable to load waymarkers",
            "Please check your connection and try again.");
        return;
    }

    // Display a placeholder image if no waymarkers are found.
    // This avoids unnecessarily loading map tiles if no waymarkers are found.
    if (waymarkers.length === 0) {
        showMapPlaceholder("No waymarkers found",
            "This trail does not have any waymarkers yet.")
        return;
    }

    status.textContent = "Map loading...";

    try {
        const map = L.map('trail-map');

        // Loads the actual map/tile from openstreetmap
        L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19, attribution:
                '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
        }).addTo(map);

        let currentMarker = null;

        // Plot each waymarker on the map
        waymarkers.forEach(waymarker => {
            const isCurrentWaymarkerId = waymarker.id === currentWaymarkerId;

            const label = document.createElement('span');
            label.textContent = `${waymarker.trailOrder} . ${waymarker.name}`;

            const popup = document.createElement('div');
            popup.className = 'waymarker-popup';

            const title = document.createElement('h3');
            title.textContent = `${waymarker.trailOrder}. ${waymarker.name}`;

            const link = document.createElement('a');
            link.textContent = 'View waymarker';
            link.href = '/waymarkers/' + waymarker.id;
            link.className = 'waymarker-popup-link';
            popup.append(title, link);

            const marker = L.marker([waymarker.latitude, waymarker.longitude], {
                title: waymarker.name
            }).bindTooltip(label, {
                permanent: true,
                direction: 'top'
            }).bindPopup(popup, {
                autoClose: !isCurrentWaymarkerId,
                closeOnClick: !isCurrentWaymarkerId,
                closeButton: !isCurrentWaymarkerId
            }).addTo(map);

            if(isCurrentWaymarkerId) {
                currentMarker = marker;
            }
        });

        // Use fit bounds to fit the map viewport around every waymarker
        if(waymarkers.length > 0) {
            const coordinates = waymarkers.map(waymarker => [
                waymarker.latitude,
                waymarker.longitude
            ]);
            map.fitBounds(coordinates, {
                padding: [50, 50],
                maxZoom: 17
            });
        }
        if (currentMarker) {
            currentMarker.openPopup();
        }
        return map;
    } catch (error) {
        console.error("Map failed to load:", error);
        showMapPlaceholder("Unable to load map", "Please try again later.")
    }
}

// Used to display error or status messages relating to the map or waymarkers
function showMapPlaceholder(title, description) {
    document.getElementById('trail-map').hidden = true;
    document.getElementById('trail-map-placeholder').hidden = false;
    document.getElementById('map-placeholder-title').textContent = title;
    document.getElementById('map-placeholder-description').textContent = description;
}

const mapContainer = document.getElementById('trail-map');
const trailId = Number(mapContainer.dataset.trailId);

initialiseMap(trailId);