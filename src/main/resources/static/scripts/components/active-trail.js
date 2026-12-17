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

// Retrieve ordered waymarkers and their collection status
// for use in the authenticated user's active trail
async function loadTrailProgress() {
    const response = await fetch(`${TRAIL_SESSION_API}/waymarkers`);

    if(!response.ok || response.redirected) {
        throw new Error("Unable to retrieve trail progress");
    }

    return await response.json();
}

// Retrieve the details of the trail associated with the current session
async function loadActiveTrailDetails(trailId) {
    const response = await fetch("/api/trails");

    if(!response.ok) {
        throw new Error("Unable to retrieve trail details.");
    }

    const trails = await response.json();

    const trail = trails.find(trail => trail.id === trailId);

    if (!trail) {
        throw new Error("Active trail could not be found.");
    }

    return trail;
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
/* CHATGPT helped create this method. I provided the panel ID 'active-trail-panel', the '.active-trail-handle'
selector, and the '.is-expanded' class that controls the panel's open state.

 I verified the functionality worked on mobile. After a swipe, 'wasDragged' prevents a follow-up click from reversing
 the change. I also checked that 'setExpanded()' updates the CSS class and accessibility attributes.*/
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

// Build the waymarker card using progress API data
function createTrailWaymarkerCard(waymarker) {
    const card = document.createElement("div");
    card.className = "active-waymarker-card";

    card.classList.toggle("is-collected", waymarker.collected);

    const image = document.createElement("img");
    image.className = "active-waymarker-image";
    image.src = waymarker.imagePath
        || "/assets/waymarkers/placeholder.jpg";

    image.alt = "";
    image.loading = "lazy";

    // Hide the image if the asset cannot be loaded
    image.addEventListener("error", () => {
        image.style.visibility = "hidden";
    });

    const content = document.createElement("div");
    content.className = "active-waymarker-content";

    const order = document.createElement("span");
    order.className = "active-waymarker-order";
    order.textContent = `Waymarker ${waymarker.trailOrder}`;

    const title = document.createElement("h4");
    title.className = "active-waymarker-name";
    title.textContent = waymarker.name;

    const status = document.createElement("span");
    status.className = "active-waymarker-status";

    if (waymarker.collected) {
        status.textContent = "Collected";
    } else if (waymarker.trailOrder === 1) {
        status.textContent = "Start here";
    } else {
        status.textContent = "Not collected";
    }

    const indicator = document.createElement("span");
    indicator.className = "active-waymarker-indicator";
    indicator.textContent = waymarker.collected ? "✓" : "○";
    indicator.setAttribute("aria-hidden", "true");

    content.append(order, title, status);
    card.append(image, content, indicator);

    return card;
}

// Update the end trail button to appear green when the trail is complete
function updateEndTrailButton(isComplete) {
    const button = document.getElementById("cancel-trail-button");

    button.classList.toggle("is-complete", isComplete);

    button.textContent = isComplete ? "🏁 End trail" : "End trail";
}

// Render the ordered waymarker cards and calculate overall trail progress
function renderTrailProgress(waymarkers) {

    const container = document.getElementById("active-trail-waymarkers");
    const progressBar = document.getElementById("active-trail-progress-bar");
    const progressLabel = document.getElementById("active-trail-progress-label");
    const instruction = document.getElementById("active-trail-instruction");

    const total = waymarkers.length;

    const collected = waymarkers.filter(
        waymarker => waymarker.collected
    ).length;

    // CHATGPT: Assisted with percentage calculation and progress bar implementation
    // PROMPT: How do I calculate the percentage of waymarkers collected,
    // ... avoid division by zero, and display the result using a progress bar
    // ... and a text label?
    const percentage = total === 0 ? 0
        : Math.round((collected / total) * 100);

    progressBar.value = percentage;

    progressLabel.textContent =
        `${collected} of ${total} waymarkers collected · ${percentage}%`;

    // Replace existing cards rather than appending duplicates
    container.replaceChildren(
        ...waymarkers.map(createTrailWaymarkerCard)
    );

    // Completed when every waymarker is collected
    const isComplete = total > 0 && collected === total;
    updateEndTrailButton(isComplete);

    if (total === 0) {
        instruction.textContent = "This trail has no waymarkers.";
    } else if (collected === total) {
        instruction.textContent = "All waymarkers collected!";
    } else if (collected === 0) {
        instruction.textContent = "Scan the first waymarker to begin.";
    } else {
        instruction.textContent = "Scan a waymarker to continue your trail.";
    }
}

// Retrieve and render the information required by the active trail panel
async function renderActiveTrailPanel(session) {

    const instruction = document.getElementById("active-trail-instruction");

    // Reset completion state before loading a different trail
    updateEndTrailButton(false);

    instruction.textContent = "Loading trail progress...";

    try {
        // Use promise all avoids waiting for the first request to finish before starting the second
        const [trail, waymarkers] = await Promise.all([
            loadActiveTrailDetails(session.trailId),
            loadTrailProgress()
        ]);

        // Ignore the response if the session changed while loading.
        if (activeTrailSession !== session) {
            return;
        }

        document.getElementById("active-trail-name")
            .textContent = trail.name;

        renderTrailProgress(waymarkers);

    } catch (error) {
        console.error("Failed to render active trail panel:", error);

        if (activeTrailSession === session) {
            instruction.textContent = "Unable to load trail progress.";
        }
    }
}

// Delete the authed user's active trail session
async function cancelTrail() {
    const response = await fetch(TRAIL_SESSION_API, {
        method: "DELETE"
    });

    if (response.redirected) {
        throw new Error("Please log in to cancel your trail.");
    }

    if (!response.ok) {
        const message = await response.text();

        throw new Error(message || "Unable to cancel trail");
    }

    activeTrailSession = null;

    announceTrailSession();
}

// Initialise the cancellation dialog
function initialiseCancelTrail() {

    const cancelButton = document.getElementById("cancel-trail-button");
    const dialog = document.getElementById("cancel-trail-dialog");
    const keepButton = document.getElementById("keep-trail-button");
    const confirmButton = document.getElementById("confirm-cancel-trail-button");
    const errorMessage = document.getElementById("cancel-trail-error");

    cancelButton.addEventListener("click", async () => {
        // Completed trails can be ended with no need for confirmation
        if (cancelButton.classList.contains("is-complete")) {
            cancelButton.disabled = true;
            try {
                await cancelTrail();
            } catch (error) {
                console.error("Failed to end trail:", error);

                document.getElementById("active-trail-instruction")
                    .textContent = error.message;
            } finally {
                cancelButton.disabled = false;
            }
            return;
        }

        // Must be confirmed before ending an incomplete trail
        errorMessage.textContent = "";
        dialog.showModal();
    });

    keepButton.addEventListener("click", () => {
        dialog.close();
    });

    confirmButton.addEventListener("click", async () => {

        // Prevent duplicate cancellation requests.
        confirmButton.disabled = true;
        keepButton.disabled = true;

        try {
            await cancelTrail();

            dialog.close();

        } catch (error) {
            console.error("Failed to cancel trail:", error);
            errorMessage.textContent = error.message;

        } finally {
            confirmButton.disabled = false;
            keepButton.disabled = false;
        }
    });
}