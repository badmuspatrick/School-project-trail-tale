// Shows the user's own location on the homepage map using their device's GPS.
// The browser's Geolocation API gives us the position, and Leaflet moves the map to it.
// AI-GENERATED (Claude Code, Claude Opus 5.5): this location script, including watching the GPS position, the
// accuracy circle, the error handling and the event that tells other scripts the location has changed.
// Code review by Patrick:
// - I checked that initialiseLocation is called from homepage.js, requestLocationForDistance from map.js and
//   homepage.js, and that map-popup.js and scanner.js listen for the location-changed event.
// - I tested the button with location allowed and with it blocked.
// - Error handling: blocked, unavailable and timed out each have their own message, and a short loss of GPS
//   keeps the dot on the map.
// Resource used: https://developer.mozilla.org/en-US/docs/Web/API/Geolocation_API

// The blue dot that shows where the user is (null until we know their position)
let userLocationDot = null;

// The light blue circle around the dot that shows how accurate the GPS position is
let accuracyCircle = null;

// The id the browser gives us when we start watching the GPS (null until we start)
let locationWatchId = null;

// true when the next GPS update should also move the map to the user
let centreOnNextUpdate = false;

// Timer that hides the error message after a few seconds
let locationMessageTimeout = null;

// The map the location is shown on (set in initialiseLocation)
let locationMap = null;

// The user's latest position as [latitude, longitude] (null until we know it)
let latestUserPosition = null;

// true when the user clicked the location button. Error messages under the button are only
// shown then; when a waymarker was selected, its popup shows the message instead (components/map.js).
let startedFromButton = false;

// What we know about the user's location. Other parts of the page read this,
// for example the waymarker popups use it to show the distance (components/map.js):
// - "not-asked":   we have not asked for the location yet
// - "finding":     waiting for the first GPS position
// - "found":       we know where the user is (see latestUserPosition)
// - "unavailable": location is blocked, or could not be found
let locationStatus = "not-asked";

// Called from pages/homepage.js once the map has been created
function initialiseLocation(map) {
    locationMap = map;

    const locationButton = document.getElementById("location-button");

    // Only the homepage has the button
    if (locationButton === null) {
        return;
    }

    locationButton.addEventListener("click", () => {
        // Clear any old error message
        showLocationMessage("");

        // Very old browsers cannot share a location at all
        if (!("geolocation" in navigator)) {
            showLocationMessage("Sorry, your browser can't share your location.");
            return;
        }

        centreOnNextUpdate = true;
        startedFromButton = true;

        if (locationWatchId === null) {
            startWatchingLocation();
        } else if (userLocationDot !== null) {
            // Already watching, so we know where the user is: just move the map back to them
            map.flyTo(userLocationDot.getLatLng(), 16);
            centreOnNextUpdate = false;
        }
    });
}

// Called when the user selects a waymarker (components/map.js and pages/homepage.js),
// so its popup can show how far away it is.
// If we have not asked for the location yet, this is when the browser asks the user for permission.
function requestLocationForDistance() {
    if (locationStatus !== "not-asked") {
        return;
    }

    // Very old browsers cannot share a location at all
    if (!("geolocation" in navigator)) {
        setLocationStatus("unavailable");
        return;
    }

    startedFromButton = false;
    startWatchingLocation();
}

// Starts watching the user's position, if we are not watching it already.
function startWatchingLocation() {
    if (locationWatchId !== null) {
        return;
    }

    setLocationButtonState("searching");
    setLocationStatus("finding");

    // Start watching the user's position. The browser runs our first function every time
    // the position changes, so the dot follows the user as they walk.
    // If something goes wrong, it runs the second function instead.
    // The first time, the browser asks the user for permission to share their location.
    // Resource used: https://developer.mozilla.org/en-US/docs/Web/API/Geolocation/watchPosition
    locationWatchId = navigator.geolocation.watchPosition(
        position => {
            showUserLocation(locationMap, position);
        },
        error => {
            handleLocationError(error);
        },
        {
            enableHighAccuracy: true, // use the device's GPS if it has one
            timeout: 15000            // give up after 15 seconds (15000 milliseconds)
        }
    );
}

// Shows the user's position as a blue dot.
// Runs every time the GPS position changes.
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

    setLocationButtonState("on");

    // Save the position so other parts of the page can use it
    latestUserPosition = userPosition;
    setLocationStatus("found");

    // Only move the map when the user asked to (clicked the button).
    // Otherwise the map would keep jumping back while they look around it.
    if (centreOnNextUpdate) {
        // flyTo moves the map with an animation. 16 is the zoom level (higher means closer).
        // Resource used: https://leafletjs.com/reference-1.9.4.html#map-flyto
        map.flyTo(userPosition, 16);
        centreOnNextUpdate = false;
    }
}

// Shows a friendly message when we can't get the user's location.
// error.code tells us what went wrong.
// Resource used: https://developer.mozilla.org/en-US/docs/Web/API/GeolocationPositionError/code
function handleLocationError(error) {
    // If we already know where the user is, a slow or missed GPS reading is only temporary
    // (for example under trees or in a tunnel). Keep watching, and the dot will move again
    // when the next position arrives. Only stop if the user has blocked location access.
    if (userLocationDot !== null && error.code !== error.PERMISSION_DENIED) {
        return;
    }

    // Stop watching, so clicking the button again starts a fresh try
    // Resource used: https://developer.mozilla.org/en-US/docs/Web/API/Geolocation/clearWatch
    navigator.geolocation.clearWatch(locationWatchId);
    locationWatchId = null;
    setLocationButtonState("off");
    setLocationStatus("unavailable");

    // If a waymarker was selected instead, its popup already shows a message
    if (!startedFromButton) {
        return;
    }

    if (error.code === error.PERMISSION_DENIED) {
        showLocationMessage("Location access is blocked. Allow location for this site in your browser settings, then try again.");
    } else if (error.code === error.POSITION_UNAVAILABLE) {
        showLocationMessage("We couldn't find your location. Check that location is turned on for your device, then try again.");
    } else if (error.code === error.TIMEOUT) {
        showLocationMessage("Finding your location took too long. Please try again.");
    }
}

// Shows a message under the location button for 8 seconds.
// Passing an empty message ("") hides it straight away.
function showLocationMessage(message) {
    const messageBox = document.getElementById("location-message");

    messageBox.textContent = message;

    // Cancel the timer from any earlier message
    clearTimeout(locationMessageTimeout);

    if (message !== "") {
        locationMessageTimeout = setTimeout(() => {
            messageBox.textContent = "";
        }, 8000); // 8 seconds
    }
}

// Changes how the button looks, so users can tell what is happening:
// - "searching": waiting for the first GPS position (the icon fades in and out)
// - "on":        we know where the user is (the icon turns blue)
// - "off":       not showing the location
// The aria-label is what screen readers read out, so it changes too.
// Resource used: https://developer.mozilla.org/en-US/docs/Web/Accessibility/ARIA/Reference/Attributes/aria-label
function setLocationButtonState(state) {
    const locationButton = document.getElementById("location-button");

    locationButton.classList.remove("is-searching", "is-on");

    if (state === "searching") {
        locationButton.classList.add("is-searching");
        locationButton.setAttribute("aria-label", "Finding your location");
    } else if (state === "on") {
        locationButton.classList.add("is-on");
        locationButton.setAttribute("aria-label", "Show my location (location is on)");
    } else {
        locationButton.setAttribute("aria-label", "Show my location");
    }

    // The title is the tooltip mouse users see, so keep it the same as the label
    locationButton.title = locationButton.getAttribute("aria-label");
}

// Saves the new location status and tells the rest of the page that the location has changed.
// It sends a "trailtales:location-changed" event (a CustomEvent), the same way
// components/browser.js sends its messages. Anything that needs the location can listen for it.
// Resource used: https://developer.mozilla.org/en-US/docs/Web/API/CustomEvent
function setLocationStatus(status) {
    locationStatus = status;
    document.dispatchEvent(new CustomEvent("trailtales:location-changed"));
}
