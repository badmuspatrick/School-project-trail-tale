async function loadTrailDetails() {
    const status = document.getElementById('trail-status');
    const details = document.getElementById('trail-details');
    const id = new URLSearchParams(window.location.search).get('id');

    if (!id || !/^[1-9]\d*$/.test(id)) {
        status.textContent = "Pick a trail from the Browse Trails page.";
        return;
    }

    try {
        const response = await fetch('/api/trails/' + id);

        if (response.status === 404) {
            status.textContent = 'This trail could not be found.';
            return;
        }
        if (!response.ok) {
            throw new Error(`Trail request failed: ${response.status}`);
        }

        const trail = await response.json();

        document.getElementById('trail-name').textContent = trail.name;
        document.getElementById('trail-description').textContent = trail.description;
        document.getElementById('trail-location').textContent = trail.location;
        document.getElementById('waymarker-count').textContent = trail.waymakerCount;

        const mapLink = document.getElementById('trail-map-link');
        const mapUrl = new URL(mapLink.href);
        mapUrl.searchParams.set('id', id);
        mapLink.href = mapUrl.href;


        details.hidden = false;
        status.textContent = '';

    } catch {
        status.textContent = 'We could not load this trail. Please check your connection and try again.';
    }
}
loadTrailDetails();