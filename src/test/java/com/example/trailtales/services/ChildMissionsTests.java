package com.example.trailtales.services;

import com.example.trailtales.models.ChildMission;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Plain JUnit tests for ChildMissions: no database or Spring needed.
// JUnit 5 guide: https://junit.org/junit5/docs/current/user-guide/
class ChildMissionsTests {

    @Test
    void emptyOrMissingDescriptionHasNoMissions() {
        assertTrue(ChildMissions.fromDescription(null).isEmpty());
        assertTrue(ChildMissions.fromDescription("   ").isEmpty());
    }

    @Test
    void questionJoinsTheInstructionBeforeIt() {
        List<ChildMission> missions = ChildMissions.fromDescription(
                "Look at the bark. Does it remind you of a map or a puzzle? Tell someone what you spotted.");

        assertEquals(2, missions.size());
        assertEquals("Look at the bark. Does it remind you of a map or a puzzle?", missions.get(0).text());
        assertEquals("Tell someone what you spotted.", missions.get(1).text());
    }

    @Test
    void missionsAreNumberedFromOne() {
        List<ChildMission> missions = ChildMissions.fromDescription("Look up. Look down. Look around.");

        assertEquals(1, missions.get(0).number());
        assertEquals(2, missions.get(1).number());
        assertEquals(3, missions.get(2).number());
    }

    @Test
    void descriptionStartingWithAQuestionKeepsItAsTheFirstMission() {
        List<ChildMission> missions = ChildMissions.fromDescription("Can you hear a bird? Look for its nest.");

        assertEquals(2, missions.size());
        assertEquals("Can you hear a bird?", missions.get(0).text());
    }

    // The real Old Oak Tree text from seed-data.sql
    @Test
    void oldOakTreeTextBecomesFiveMissions() {
        String oakTree = "Look up at the Old Oak Tree. Can you follow one branch from the trunk all the way to its tip? "
                + "Look at the bark. Does it remind you of a map or a puzzle? "
                + "If you can see leaves, look for the rounded bumps along their edges. "
                + "If the branches are bare, see what shapes they make against the sky. "
                + "Tell someone what you spotted.";

        assertEquals(5, ChildMissions.fromDescription(oakTree).size());
    }

    @Test
    void iconMatchesWhatTheChildIsAskedToDo() {
        assertEquals("👂", ChildMissions.pickIcon("Pause by the bridge and listen."));
        assertEquals("👂", ChildMissions.pickIcon("Count how many different sounds you can hear."));
        assertEquals("🔢", ChildMissions.pickIcon("How many shades of green can you count?"));
        assertEquals("💬", ChildMissions.pickIcon("Tell someone what you spotted."));
        assertEquals("🔍", ChildMissions.pickIcon("Can you spot a duck?"));
        assertEquals("👀", ChildMissions.pickIcon("Look up at the tree."));
    }
}
