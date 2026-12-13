package com.example.trailtales.models;

// One waymarker on a trail and how many times its QR code has been scanned.
// Used by the admin trail details page to show "scans per waymarker".
// scanCount counts every scan (guests included); uniqueUserCount counts how many
// different logged-in users scanned it (guests can't be told apart, so they are left out).
// A record is a short way to write a class that only holds data:
// https://docs.oracle.com/en/java/javase/21/language/records.html
public record WaymarkerScanCount(
        Integer waymarkerId,
        String waymarkerName,
        int trailOrder,
        int scanCount,
        int uniqueUserCount
) {
}
