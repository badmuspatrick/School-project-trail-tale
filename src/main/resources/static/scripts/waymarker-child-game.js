// Child Mode mission game on the waymarker page.
//
// - Shows one mission card at a time (less reading for children)
// - "I did it!" lights up a star, adds points and moves to the next mission
// - "Read it to me" reads just that mission aloud
// - After the last mission it shows a trophy and, for a logged-in child who scanned the
//   QR code, saves the bonus points to their account (ChildChallengeController.java)
//
// AI-GENERATED (Claude Code, Claude Opus 5.5): this mission game, including the speech, the star and points
// updates, saving the points and the confetti.
// Code review by Patrick:
// - I checked the ids and class names against waymarker.html, and that savePoints sends accessCode to
//   ChildChallengeController.
// - I tested the whole game as a guest, logged in, and a second time to see the "already won" message.
// - Error handling: I checked the messages for an expired login, an error from the server and no internet.
//   The read button is hidden if the browser can't speak.
// Web Speech API: https://developer.mozilla.org/en-US/docs/Web/API/SpeechSynthesis
// fetch:          https://developer.mozilla.org/en-US/docs/Web/API/Fetch_API/Using_Fetch
(() => {
    const game = document.getElementById('child-version');
    if (!game) return;

    const missions = Array.from(game.querySelectorAll('.mission'));
    const stars = Array.from(game.querySelectorAll('.game-star'));
    const pointsText = document.getElementById('game-points');
    const finish = game.querySelector('.game-finish');
    const finishMessage = game.querySelector('.finish-message');
    const confetti = game.querySelector('.confetti');
    const playAgainButton = game.querySelector('.play-again');

    const pointsPerMission = Number(game.dataset.pointsPerMission) || 0;
    const mode = game.dataset.mode; // "earn", "guest" or "browse" (see waymarker.html)

    if (missions.length === 0) return;

    // Lets waymarker.css hide every mission except the current one.
    // Without JavaScript the class is never added, so all the missions are still shown.
    game.classList.add('is-playing');

    let current = 0;
    let points = 0;

    function showMission(index) {
        missions.forEach((mission, i) => {
            mission.classList.toggle('is-current', i === index);
        });
    }

    /* ---------- Read a mission aloud ---------- */
    const canSpeak = 'speechSynthesis' in window && 'SpeechSynthesisUtterance' in window;

    missions.forEach((mission) => {
        const readButton = mission.querySelector('.mission-read');

        if (!canSpeak) {
            readButton.hidden = true; // this browser cannot read aloud
            return;
        }

        readButton.addEventListener('click', () => {
            const words = mission.querySelector('.mission-text').textContent;
            const utterance = new SpeechSynthesisUtterance(words);
            utterance.lang = document.documentElement.lang || 'en-GB';
            utterance.rate = 0.9; // a little slower for children
            window.speechSynthesis.cancel(); // stop anything that is already being read
            window.speechSynthesis.speak(utterance);
        });
    });

    /* ---------- "I did it!" ---------- */
    missions.forEach((mission, index) => {
        mission.querySelector('.mission-done').addEventListener('click', () => {
            if (canSpeak) window.speechSynthesis.cancel();

            stars[index].classList.add('is-earned');
            points += pointsPerMission;
            pointsText.textContent = points;

            // Restart the "pop" animation on the score each time
            // (reading offsetWidth forces the browser to notice the class was removed)
            pointsText.classList.remove('is-bumped');
            void pointsText.offsetWidth;
            pointsText.classList.add('is-bumped');

            current = index + 1;

            if (current < missions.length) {
                showMission(current);
                missions[current].querySelector('.mission-done').focus();
            } else {
                finishGame();
            }
        });
    });

    /* ---------- The end ---------- */
    function finishGame() {
        showMission(-1); // hide all missions
        finish.hidden = false;
        throwConfetti();
        playAgainButton.focus();

        if (mode === 'earn') {
            finishMessage.textContent = 'Saving your points...';
            savePoints();
        } else if (mode === 'guest') {
            finishMessage.textContent = 'Great exploring! Ask a grown-up to log in next time so your points are saved.';
        } else {
            finishMessage.textContent = 'Great exploring! Find this waymarker on the trail and scan its QR code to win real points.';
        }
    }

    async function savePoints() {
        try {
            const response = await fetch('/account/child-challenges', {
                method: 'POST',
                // Sent like a normal form, so the controller can read it with @RequestParam
                body: new URLSearchParams({ accessCode: game.dataset.accessCode })
            });

            // If the login has run out, Spring Security sends the request to the login page instead
            if (response.redirected) {
                finishMessage.textContent = 'Log in again to save your points.';
                return;
            }

            if (!response.ok) {
                const error = await response.json().catch(() => ({}));
                finishMessage.textContent = error.message || 'Your points could not be saved this time.';
                return;
            }

            const result = await response.json();

            if (result.alreadyCompleted) {
                finishMessage.textContent = 'You already won the bonus here. Great exploring again! You have '
                    + result.totalPoints + ' points.';
            } else {
                finishMessage.textContent = '+' + result.pointsEarned + ' bonus points saved to your account! You now have '
                    + result.totalPoints + ' points.';
            }
        } catch (error) {
            finishMessage.textContent = 'Your points could not be saved. Check your internet connection.';
        }
    }

    // Adds coloured paper pieces that fall down (the animation is in waymarker.css)
    function throwConfetti() {
        const colours = ['#1e5b36', '#f4b400', '#e85d3a', '#3a86e8', '#8bc34a'];
        confetti.replaceChildren();

        for (let i = 0; i < 24; i++) {
            const piece = document.createElement('span');
            piece.style.left = Math.random() * 100 + '%';
            piece.style.background = colours[i % colours.length];
            piece.style.animationDelay = Math.random() * 0.6 + 's';
            confetti.appendChild(piece);
        }
    }

    /* ---------- Play again ---------- */
    playAgainButton.addEventListener('click', () => {
        current = 0;
        points = 0;
        pointsText.textContent = 0;
        stars.forEach((star) => star.classList.remove('is-earned'));
        finish.hidden = true;
        showMission(0);
        missions[0].querySelector('.mission-done').focus();
    });

    // Stop reading if Child Mode is switched off or the page is left
    document.addEventListener('trailtales:childmode', () => {
        if (canSpeak) window.speechSynthesis.cancel();
    });
    window.addEventListener('pagehide', () => {
        if (canSpeak) window.speechSynthesis.cancel();
    });

    showMission(0);
})();
