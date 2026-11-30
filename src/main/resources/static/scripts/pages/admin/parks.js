$(document).ready(function () {

    const nameInput = $('#name');
    const nameError = $('#name-error');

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
    //stop the form from submitting if the name is invalid
    nameInput.closest("form").on("submit", function (e) {
        if (!validateParkName()) {
            e.preventDefault();
        }
    })
})
