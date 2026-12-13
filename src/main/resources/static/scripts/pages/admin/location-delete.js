$(document).ready(function () {

    $("#delete-location-form").on("submit", function (event) {

        const confirmed = window.confirm(
            "Are you sure you want to delete this location?"
        );

        if (!confirmed) {
            event.preventDefault();
        }

    });

});