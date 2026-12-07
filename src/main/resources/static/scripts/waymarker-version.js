const toggle = document.getElementById('child-version-toggle');
const adultVersion = document.getElementById('adult-version');
const childVersion = document.getElementById('child-version');

function showSelectedVersion() {
    const showChildVersion = toggle.checked;

    adultVersion.hidden = showChildVersion;
    childVersion.hidden = !showChildVersion;
}
toggle.addEventListener('change', showSelectedVersion);
showSelectedVersion();