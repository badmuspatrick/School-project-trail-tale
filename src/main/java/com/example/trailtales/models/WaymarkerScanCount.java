package com.example.trailtales.models;

// One waymarker on a trail and how many times its QR code has been scanned.
// Used by the admin trail details page to show "scans per waymarker".
// A record is a short way to write a class that only holds data:
// https://docs.oracle.com/en/java/javase/21/language/records.html
public record WaymarkerScanCount(
        Integer waymarkerId,
        String waymarkerName,
        int trailOrder,
        int scanCount
) {
}
