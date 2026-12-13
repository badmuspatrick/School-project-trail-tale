$(document).ready(function () {

    const nameInput = $('#name');
    const nameError = $('#name-error');

    const locationInput = $("#location");
    const locationError = $("#location-error");

    const latitudeInput = $("#latitude");
    const latitudeError = $("#latitude-error");

    const longitudeInput = $("#longitude");
    const longitudeError = $("#longitude-error");

    function validateLocationName() {
        const name = nameInput.val().trim();


        if (name.length === 0) {
            nameError.text("location name cant be empty or has only spaces");
            nameError.prop('hidden', false);
            return false;
        }
        nameError.text("");
        nameError.prop('hidden', true);
        return true;
    }

    //check location name on while typing
    nameInput.on('input', function () {
        validateLocationName();
    })
    //stop the form from submitting if the name or location or lat or lon is invalid
    nameInput.closest("form").on("submit", function (event) {
        const isNameValid = validateLocationName();
        const isLocationValid = validateLocationAddress();
        const isLatitudeValid = validateLatitude();
        const isLongitudeValid = validateLongitude();

        if (!isNameValid ||
            !isLocationValid ||
            !isLatitudeValid ||
            !isLongitudeValid) {

            event.preventDefault();
        }
    })

    function validateLocationAddress() {
        const location = locationInput.val().trim();

        if (location.length === 0) {
            locationError.text(" location address cannot be empty or contain only spaces.");
            locationError.prop("hidden", false);
            return false;
        }

        locationError.text("");
        locationError.prop("hidden", true);
        return true;
    }
    locationInput.on("input", function () {
        validateLocationAddress();
    })

    function validateLatitude() {
        const latitude = latitudeInput.val().trim();

        //latitude is optional
        if (latitude === "" && !latitudeInput[0].validity.badInput) {
            latitudeError.text("");
            latitudeError.prop("hidden", true);
            return true;
        }

        const latitudeNumber = Number(latitude);

        if (latitudeInput[0].validity.badInput ||
            !Number.isFinite(latitudeNumber) ||
            latitudeNumber < -90 ||
            latitudeNumber > 90) {

            latitudeError.text("Latitude must be between -90 and 90.");
            latitudeError.prop("hidden", false);
            return false;
        }

        latitudeError.text("");
        latitudeError.prop("hidden", true);
        return true;
    }
    latitudeInput.on("input", function () {
        validateLatitude();
    })

    function validateLongitude() {
        const longitude = longitudeInput.val().trim();

        //longitude is optional
        if (longitude === "" && !longitudeInput[0].validity.badInput) {
            longitudeError.text("");
            longitudeError.prop("hidden", true);
            return true;
        }

        const longitudeNumber = Number(longitude);

        if (longitudeInput[0].validity.badInput ||
            !Number.isFinite(longitudeNumber) ||
            longitudeNumber < -180 ||
            longitudeNumber > 180) {

            longitudeError.text("Longitude must be between -180 and 180.");
            longitudeError.prop("hidden", false);
            return false;
        }

        longitudeError.text("");
        longitudeError.prop("hidden", true);
        return true;
    }
    longitudeInput.on("input", function () {
        validateLongitude();
    });
})

