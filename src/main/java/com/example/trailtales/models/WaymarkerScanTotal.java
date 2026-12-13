package com.example.trailtales.models;

// One waymarker at a location with its scan totals, whether or not it is on a trail.
// Used by the admin "Waymarker scans" page so park owners can see every waymarker's numbers.
// scanCount counts every scan (guests included); uniqueUserCount counts how many different
// logged-in users scanned it (guests can't be told apart, so they are left out).
// trailCount is how many trails the waymarker is on (0 means it is not on any trail).
public record WaymarkerScanTotal(
        Integer waymarkerId,
        String waymarkerName,
        int trailCount,
        int scanCount,
        int uniqueUserCount
) {
}
