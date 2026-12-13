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

    activeTrailSession = await response.json();

    announceTrailSession();

    return activeTrailSession;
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

// CHATGPT method level implementation
// PROMPT: create a javascript method to manage the expansion and collapse of the trail component on mobile
// ... devices.
function initialiseActiveTrailHandle() {
    const panel = document.getElementById("active-trail-panel");

    if (!panel) {
        return;
    }

    const handle = panel.querySelector(".active-trail-handle");

    if (!handle) {
        return;
    }

    let startY = 0;
    let dragging = false;
    let wasDragged = false;

    function setExpanded(expanded) {
        panel.classList.toggle("is-expanded", expanded);
        handle.setAttribute("aria-expanded", String(expanded));

        handle.setAttribute("aria-label",
            expanded ? "Collapse active trail panel" : "Expand active trail panel");
    }

    handle.addEventListener("pointerdown", event => {
        startY = event.clientY;
        dragging = true;
        wasDragged = false;

        handle.setPointerCapture(event.pointerId);
    });

    handle.addEventListener("pointerup", event => {
        if (!dragging) {
            return;
        }

        const distance = event.clientY - startY;

        dragging = false;

        if(distance < -30) {
            setExpanded(true);
            wasDragged = true;
        } else if (distance > 30) {
            setExpanded(false);
            wasDragged = true;
        }
    });

    handle.addEventListener("pointercancel", () => {
        dragging = false;
        wasDragged = false;
    });

    handle.addEventListener("click", () => {
        if (wasDragged) {
            wasDragged = false;
            return;
        }

        setExpanded(!panel.classList.contains("is-expanded"));
    });
}