// Shows the user's own location on the homepage map using their device's GPS.
// The browser's Geolocation API gives us the position, and Leaflet moves the map to it.
// Resource used: https://developer.mozilla.org/en-US/docs/Web/API/Geolocation_API

// Called from pages/homepage.js once the map has been created
function initialiseLocation(map) {
    const locationButton = document.getElementById("location-button");

    // Only the homepage has the button
    if (locationButton === null) {
        return;
    }

    locationButton.addEventListener("click", () => {
        // Ask the browser for the user's position.
        // The first time, the browser asks the user for permission to share their location.
        // Resource used: https://developer.mozilla.org/en-US/docs/Web/API/Geolocation/getCurrentPosition
        navigator.geolocation.getCurrentPosition(position => {
            showUserLocation(map, position);
        });
    });
}

// Moves the map to the user's position
function showUserLocation(map, position) {
    const latitude = position.coords.latitude;
    const longitude = position.coords.longitude;

    // flyTo moves the map with an animation. 16 is the zoom level (higher means closer).
    // Resource used: https://leafletjs.com/reference-1.9.4.html#map-flyto
    map.flyTo([latitude, longitude], 16);
}
