// Shows the user's own location on the homepage map using their device's GPS.
// The browser's Geolocation API gives us the position, and Leaflet moves the map to it.
// Resource used: https://developer.mozilla.org/en-US/docs/Web/API/Geolocation_API

// The blue dot that shows where the user is (null until we know their position)
let userLocationDot = null;

// The light blue circle around the dot that shows how accurate the GPS position is
let accuracyCircle = null;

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

// Shows the user's position as a blue dot and moves the map to it
function showUserLocation(map, position) {
    const latitude = position.coords.latitude;
    const longitude = position.coords.longitude;
    const userPosition = [latitude, longitude];

    // GPS is not exact. accuracy is how far away (in metres) the user could really be.
    // Resource used: https://developer.mozilla.org/en-US/docs/Web/API/GeolocationCoordinates/accuracy
    const accuracyInMetres = position.coords.accuracy;

    // Draw the accuracy circle first so the dot sits on top of it
    if (accuracyCircle === null) {
        // Unlike circleMarker, a circle's radius is in metres, so it grows and shrinks with the zoom
        // Resource used: https://leafletjs.com/reference-1.9.4.html#circle
        accuracyCircle = L.circle(userPosition, {
            radius: accuracyInMetres,
            color: "#2469d8",
            weight: 1,
            fillColor: "#2469d8",
            fillOpacity: 0.15,
            interactive: false // clicks go through it to the map
        });
        accuracyCircle.addTo(map);
    } else {
        accuracyCircle.setLatLng(userPosition);
        // Resource used: https://leafletjs.com/reference-1.9.4.html#circle-setradius
        accuracyCircle.setRadius(accuracyInMetres);
    }

    // Draw the dot the first time. After that, just move the existing dot.
    if (userLocationDot === null) {
        // A circleMarker stays the same size on screen when the map is zoomed
        // Resource used: https://leafletjs.com/reference-1.9.4.html#circlemarker
        userLocationDot = L.circleMarker(userPosition, {
            radius: 8,            // size in pixels
            color: "white",       // border colour
            weight: 3,            // border width in pixels
            fillColor: "#2469d8", // blue, like most map apps use for "you are here"
            fillOpacity: 1
        });

        // Show "You are here" when the dot is hovered or tapped
        // Resource used: https://leafletjs.com/reference-1.9.4.html#layer-bindtooltip
        userLocationDot.bindTooltip("You are here");
        userLocationDot.addTo(map);
    } else {
        // Resource used: https://leafletjs.com/reference-1.9.4.html#circlemarker-setlatlng
        userLocationDot.setLatLng(userPosition);
    }

    // flyTo moves the map with an animation. 16 is the zoom level (higher means closer).
    // Resource used: https://leafletjs.com/reference-1.9.4.html#map-flyto
    map.flyTo(userPosition, 16);
}
