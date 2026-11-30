// https://stackoverflow.com/questions/32378590/set-date-input-fields-max-date-to-today
// Taken from above link, created by: Shrinivas Pai.
// This is used for the date input in the signup form (date of birth).
var today = new Date();
var dd = today.getDate();
var mm = today.getMonth() + 1; //January is 0!
var yyyy = today.getFullYear();

if (dd < 10) {
    dd = '0' + dd;
}

if (mm < 10) {
    mm = '0' + mm;
}

today = yyyy + '-' + mm + '-' + dd;
document.getElementById("signup-date-of-birth").setAttribute("max", today);