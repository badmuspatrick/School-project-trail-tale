let activeTrailSession = null;
const TRAIL_SESSION_API = "/api/me/trail-session";

// Retrieve a user's persisted trail session
async function loadTrailSession() {
    const response = await fetch(TRAIL_SESSION_API);

    if(response.status === 204) {
        activeTrailSession = null;
        return null;
    }

    if(!response.ok || response.redirected) {
        throw new Error("Unable to retrieve trail session.");
    }

    activeTrailSession = await response.json();

    return activeTrailSession;
}

// Create a new trail session for the authenticated user
async function startTrail(trailId) {
    const response = await fetch(TRAIL_SESSION_API, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            trailId: trailId
        })
    });

    if (response.redirected) {
        throw new Error("Please log in to start a trail");
    }

    if (!response.ok) {
        const message = await response.text();

        throw new Error(message || "Unable to start trail.");
    }
}

// Used to tell other homepage components that the trail session has changed
function announceTrailSession() {
    document.dispatchEvent(new CustomEvent(
        "trailtales:session-changed", {
            detail: {
                session: activeTrailSession
            }
        }
    ));
}