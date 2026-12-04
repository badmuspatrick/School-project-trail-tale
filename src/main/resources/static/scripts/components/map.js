// Resource used to learn the Leaflet map methods and options: https://leafletjs.com/reference-1.9.4.html#marker
function initialiseMap() {
    const map = L.map("trail-map",{
        zoomControl: false
    }).setView([51.4816, -3.1791], 13);

    // Loads the actual map/tile from openstreetmap
    L.tileLayer("http://tile.openstreetmap.org/{z}/{x}/{y}.png", {
        maxZoom: 19,
        attribution:
            '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(map);

    L.control.zoom({
        position: 'bottomright'
    }).addTo(map);

    return map;
}