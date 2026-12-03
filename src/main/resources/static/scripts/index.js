document.addEventListener("DOMContentLoaded", () => {
    const selector = document.querySelector(".location-selector");
    const parkName = document.querySelector(".park-name");
    const parkLocation = document.querySelector(".park-location");

    if (selector && parkName && parkLocation) {
        selector.addEventListener("click", (event) => {
            const option = event.target.closest(".location-options button");

            if (!option) {
                return;
            }

            event.preventDefault();
            parkName.textContent = option.dataset.park;
            parkLocation.textContent = option.dataset.location;
            selector.removeAttribute("open");
        });
    }

    initialiseTrailMap();
});

function initialiseTrailMap() {
    const mapElement = document.getElementById("trail-map");

    if (!mapElement || typeof L === "undefined") {
        return;
    }

    const defaultLocation = [51.4880, -3.1840];
    const map = L.map(mapElement, {
        scrollWheelZoom: false,
        touchZoom: false
    }).setView(defaultLocation, 15);

    let locationResolved = !navigator.geolocation;
    let tilesReady = false;

    const refreshMapSize = () => {
        map.invalidateSize({ pan: false });
    };

    requestAnimationFrame(refreshMapSize);
    window.setTimeout(refreshMapSize, 250);
    window.addEventListener("resize", refreshMapSize);

    if (typeof ResizeObserver !== "undefined") {
        const resizeObserver = new ResizeObserver(refreshMapSize);
        resizeObserver.observe(mapElement);
    }

    map.whenReady(() => {
        refreshMapSize();
        window.setTimeout(refreshMapSize, 300);
    });

    const revealMapWhenReady = () => {
        if (!locationResolved || !tilesReady) {
            return;
        }

        refreshMapSize();
        mapElement.classList.remove("map-loading");
    };

    const tileLayer = L.tileLayer("https://tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    });

    tileLayer.on("loading", () => {
        tilesReady = false;
        mapElement.classList.add("map-loading");
    });

    tileLayer.on("load", () => {
        tilesReady = true;
        requestAnimationFrame(revealMapWhenReady);
    });

    tileLayer.addTo(map);

    const addNearbyWaymarkers = (location, userMarker = null) => {
        const nearbyPoints = Array.from({ length: 3 }, () => [
            location[0] + (Math.random() - 0.5) * 0.003,
            location[1] + (Math.random() - 0.5) * 0.004
        ]);

        const mapPoints = [location, ...nearbyPoints];

        nearbyPoints.forEach((point, index) => {
            L.marker(point)
                .addTo(map)
                .bindPopup(`<strong>Waymarker ${index + 1}</strong><br>Nearby trail point`);
        });

        L.polyline(mapPoints, {
            color: "#26764f",
            weight: 5,
            dashArray: "8 8"
        }).addTo(map);

        if (userMarker) {
            userMarker.addTo(map);
        }

        map.fitBounds(L.latLngBounds(mapPoints), {
            padding: [55, 55],
            maxZoom: 16,
            animate: false
        });
    };

    const addUserLocation = (position) => {
        const userLocation = [
            position.coords.latitude,
            position.coords.longitude
        ];

        const userMarker = L.circleMarker(userLocation, {
            radius: 9,
            color: "#ffffff",
            weight: 5,
            fillColor: "#2469d8",
            fillOpacity: 1
        }).bindPopup("You are here");

        addNearbyWaymarkers(userLocation, userMarker);
        locationResolved = true;
        revealMapWhenReady();
    };

    if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
            addUserLocation,
            () => {
                locationResolved = true;
                addNearbyWaymarkers(defaultLocation);
                revealMapWhenReady();
            },
            {
                enableHighAccuracy: true,
                timeout: 10000,
                maximumAge: 60000
            }
        );
    } else {
        addNearbyWaymarkers(defaultLocation);
        revealMapWhenReady();
    }
}
