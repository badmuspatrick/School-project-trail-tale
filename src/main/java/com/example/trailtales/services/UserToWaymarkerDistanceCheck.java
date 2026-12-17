package com.example.trailtales.services;

// TAKEN FROM: https://www.baeldung.com/java-find-distance-between-points

public class UserToWaymarkerDistanceCheck {

    // Guide value given is 6371, in kilometers, so it has been converted to output measurements in meters.
    static int EARTH_RADIUS = 6371000;

    static double haversine(double val) {
        return Math.pow(Math.sin(val / 2), 2);
    }

    public static Double calculateDistanceToWaymarker(Double userLatitude, Double userLongitude, Double waymarkerLatitude, Double waymarkerLongitude) {

        double dLat = Math.toRadians((waymarkerLatitude - userLatitude));
        double dLong = Math.toRadians((waymarkerLongitude - userLongitude));

        userLatitude = Math.toRadians(userLatitude);
        waymarkerLatitude = Math.toRadians(waymarkerLatitude);

        double a = haversine(dLat) + Math.cos(userLatitude) * Math.cos(waymarkerLatitude) * haversine(dLong);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS * c;
    }
}
