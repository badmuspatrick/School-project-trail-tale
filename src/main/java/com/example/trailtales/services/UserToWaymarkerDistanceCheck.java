package com.example.trailtales.services;

import net.sf.geographiclib.Geodesic;
import net.sf.geographiclib.GeodesicData;

// INITIALLY TAKEN FROM: https://www.baeldung.com/java-find-distance-between-points

// REWORKED TO USE GEOGRAPHICLIB, USING THIS PYTHON GUIDE AND MANUALLY ADJUSTED FOR JAVA BY ME:
// https://en.moonbooks.org/Articles/How-to-calculate-the-distance-between-two-geographical-points-defined-by-latitudes-and-longitudes-using-Python/

public class UserToWaymarkerDistanceCheck {

    public static Double calculateDistanceToWaymarker(Double userLatitude, Double userLongitude, Double waymarkerLatitude, Double waymarkerLongitude) {

        GeodesicData geoData = Geodesic.WGS84.Inverse(userLatitude, userLongitude, waymarkerLatitude, waymarkerLongitude);

        double dist = geoData.s12;

        return dist;
    }
}
