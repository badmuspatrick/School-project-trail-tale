async function initialiseHomepage() {
    const map = initialiseMap();

    try {
        const waymarkers = await loadWaymarkers();

        plotWaymarkers(map, waymarkers);

    } catch (error) {
        console.error('Failed to load waymarkers:', error);
    }
}

initialiseHomepage();