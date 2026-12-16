$(document).ready(function () {

    $("#delete-park-form").on("submit", function (event) {

        const confirmed = window.confirm(
            "Are you sure you want to delete this park?"
        );

        if (!confirmed) {
            event.preventDefault();
        }

    });

});