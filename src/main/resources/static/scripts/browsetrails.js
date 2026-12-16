// The skeleton for this script was gotten from ChatGPT the prompt was: Write the vanilla JavaScript for the Discovery page of TrailTales, a responsive web app with a Spring Boot backend.
//
// The HTML already contains a list with ID `trail-list` and a status element with ID `trail-status`.
//
// Create an async function named `loadTrails()` that:
// 1. Fetches `GET /api/trails`, which returns a JSON array of trails, each with an `id` and a `name`.
// 2. Displays “No trails are available right now.” and returns early if the array is empty.
// 3. Uses `replaceChildren()` to display the list, then clears the status text.
// 4. Uses `try/catch` to display “We couldn’t load the trails. Please try again.” if loading fails.


const trailList = document.getElementById('trail-list');
const trailStatus = document.getElementById('trail-status');

async function loadTrails() {
    try {
        const response = await fetch('/api/trails');
        if (!response.ok) {
            throw new Error(`Trail request failed: ${response.status}`);
        }
        const trails = await response.json();

        if (trails.length === 0) {
            trailStatus.textContent = 'No trails are available right now.';
            return;
        }
        const items = trails.map(({ id, name, location, waymarkerCount}) => {
            const item = document.createElement('li');
            const link = document.createElement('a');
            const query = new URLSearchParams({ id });

            // New structure for trail listings
            link.href = `trail-details?${query}`;
            link.className = 'trail-card';

            const header = document.createElement('div');
            header.className = 'trail-card-header';

            const title = document.createElement('h2');
            title.textContent = name;

            const locationText = document.createElement('p');
            locationText.className = 'trail-card-location';
            locationText.textContent = location;

            const meta = document.createElement('span');
            meta.className = 'trail-card-meta';
            meta.textContent = `${waymarkerCount} waymarkers`;

            header.append(title);
            link.append(header, locationText, meta);
            item.append(link);

            return item;
        });
        trailList.replaceChildren(...items);
        trailStatus.textContent = '';
        // This was not actually logging anything previously.
    } catch (error) {
        console.error('Failed to load trails: ', error);
        trailStatus.textContent = 'We could not load the trails. Please try again.';
    }



}
loadTrails();