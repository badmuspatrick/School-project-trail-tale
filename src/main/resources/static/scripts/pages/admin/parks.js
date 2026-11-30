$(document).ready(function () {

    const nameInput = $('#name');
    const nameError = $('#name-error');

    const locationInput = $("#location");
    const locationError = $("#location-error");

    function validateParkName() {
        const name = nameInput.val().trim();


        if (name.length === 0) {
            nameError.text("park name cant be empty or has only spaces");
            nameError.prop('hidden', false);
            return false;
        }
        nameError.text("");
        nameError.prop('hidden', true);
        return true;
    }

    //check park name on while typing
    nameInput.on('input', function () {
        validateParkName();
    })
    //stop the form from submitting if the name or location is invalid
    nameInput.closest("form").on("submit", function (event) {
        const isNameValid = validateParkName();
        const isLocationValid = validateParkLocation();

        if (!isNameValid || !isLocationValid) {
            event.preventDefault();
        }
    })

    function validateParkLocation() {
        const location = locationInput.val().trim();

        if (location.length === 0) {
            locationError.text("Park location cannot be empty or contain only spaces.");
            locationError.prop("hidden", false);
            return false;
        }

        locationError.text("");
        locationError.prop("hidden", true);
        return true;
    }
    locationInput.on("input", function () {
        validateParkLocation();
    });

})

