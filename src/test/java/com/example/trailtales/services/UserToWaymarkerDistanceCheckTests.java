package com.example.trailtales.services;

import com.example.trailtales.controllers.WaymarkerController;
import org.junit.jupiter.api.Test;

import static com.example.trailtales.services.UserToWaymarkerDistanceCheck.calculateDistanceToWaymarker;
import static org.junit.jupiter.api.Assertions.*;

public class UserToWaymarkerDistanceCheckTests {

    private static final double OLD_OAK_TREE_LATITUDE = 51.4869;
    private static final double OLD_OAK_TREE_LONGITUDE = -3.2720;

    private static final double USER_ON_TOP_LATITUDE = 51.4869;
    private static final double USER_ON_TOP_LONGITUDE = -3.2720;
    private static final double USER_ON_TOP_EXPECTED_DIST = 0; // Same exact location, 0 distance expected.

    private static final double USER_IN_RANGE_LATITUDE = 51.4873;
    private static final double USER_IN_RANGE_LONGITUDE = -3.2720;
    private static final double USER_IN_RANGE_EXPECTED_DIST = 44.5; // 44.5 metres of distance expected roughly

    private static final double USER_OUT_OF_RANGE_LATITUDE = 51.4874;
    private static final double USER_OUT_OF_RANGE_LONGITUDE = -3.2720;
    private static final double USER_OUT_OF_RANGE_EXPECTED_DIST = 55.6; // 55.6 metres of distance expected roughly

    @Test
    void userOnTopOfWaymarkerGetsZeroDistance() {
        double dist = calculateDistanceToWaymarker(USER_ON_TOP_LATITUDE, USER_ON_TOP_LONGITUDE,
                OLD_OAK_TREE_LATITUDE, OLD_OAK_TREE_LONGITUDE);

        // A small margin of error (0.5) to allow room for the calculation to be slightly off
        assertEquals(USER_ON_TOP_EXPECTED_DIST, dist, 0.5);
    }

    @Test
    void userInRangeOfWaymarkerGetsExpectedDistance() {
        double dist = calculateDistanceToWaymarker(USER_IN_RANGE_LATITUDE, USER_IN_RANGE_LONGITUDE,
                OLD_OAK_TREE_LATITUDE, OLD_OAK_TREE_LONGITUDE);

        assertEquals(USER_IN_RANGE_EXPECTED_DIST, dist, 0.5);
    }

    @Test
    void userInRangeOfWaymarkerIsInProximity() {
        double dist = calculateDistanceToWaymarker(USER_IN_RANGE_LATITUDE, USER_IN_RANGE_LONGITUDE,
                OLD_OAK_TREE_LATITUDE, OLD_OAK_TREE_LONGITUDE);

        boolean isInRange = dist <= WaymarkerController.VALID_DISTANCE_TO_WAYMARKER_IN_METERS;

        assertTrue(isInRange);
    }

    @Test
    void userOutOfRangeOfWaymarkerGetsExpectedDistance() {
        double dist = calculateDistanceToWaymarker(USER_OUT_OF_RANGE_LATITUDE, USER_OUT_OF_RANGE_LONGITUDE,
                OLD_OAK_TREE_LATITUDE, OLD_OAK_TREE_LONGITUDE);

        assertEquals(USER_OUT_OF_RANGE_EXPECTED_DIST, dist, 0.5);
    }

    @Test
    void userOutOfRangeOfWaymarkerIsNotInProximity() {
        double dist = calculateDistanceToWaymarker(USER_OUT_OF_RANGE_LATITUDE, USER_OUT_OF_RANGE_LONGITUDE,
                OLD_OAK_TREE_LATITUDE, OLD_OAK_TREE_LONGITUDE);

        boolean isInRange = dist <= WaymarkerController.VALID_DISTANCE_TO_WAYMARKER_IN_METERS;

        assertFalse(isInRange);
    }
}
