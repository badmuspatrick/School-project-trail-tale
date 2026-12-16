package com.example.trailtales.repositories;

import com.example.trailtales.models.WaymarkerScanCount;
import com.example.trailtales.models.WaymarkerScanTotal;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// AI-GENERATED (Claude Code, Claude Opus 5.5): the Mockito set-up and the tests in this class.
// Code review by Patrick:
// - I checked that the mocked JdbcTemplate calls match the calls in WaymarkerScanRepository.
// - I ran all 7 tests and they pass.
// - Error handling: guest scans (null user) and a null count from the database are both tested.
// - Not covered: the SQL doesn't really run here. WaymarkerScanRepositoryTests does that.
// Mockito tests for WaymarkerScanRepository. JdbcTemplate (the class that talks to the database)
// is replaced with a mock, so these tests check WHAT the repository sends to the database
// without needing a database. WaymarkerScanRepositoryTests checks the real SQL against H2.
// Mockito guide: https://site.mockito.org/
// ArgumentCaptor (to read the SQL that was sent): https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/ArgumentCaptor.html
class WaymarkerScanRepositoryMockTests {

    private final JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private final WaymarkerScanRepository repository = new WaymarkerScanRepository(jdbc);

    // ---------- Saving a scan ----------

    @Test
    void recordScanInsertsTheWaymarkerAndUser() {
        repository.recordScan(1, 7L);

        verify(jdbc).update(contains("INSERT INTO waymarker_scans"), eq(1), eq(7L));
    }

    @Test
    void guestScanIsInsertedWithANullUser() {
        repository.recordScan(1, null);

        verify(jdbc).update(contains("INSERT INTO waymarker_scans"), eq(1), isNull());
    }

    // ---------- Counting one waymarker's scans ----------

    @Test
    void countReturnsTheNumberFromTheDatabase() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class), eq(1))).thenReturn(4);

        assertEquals(4, repository.countScansForWaymarker(1));
    }

    @Test
    void countIsZeroWhenTheDatabaseGivesBackNull() {
        when(jdbc.queryForObject(anyString(), eq(Integer.class), eq(1))).thenReturn(null);

        assertEquals(0, repository.countScansForWaymarker(1));
    }

    // ---------- Trail scan counts ----------

    @Test
    @SuppressWarnings("unchecked")
    void trailCountsAskForTheRightTrailAndCountUniqueUsersWithDistinct() {
        List<WaymarkerScanCount> fromDatabase = List.of(new WaymarkerScanCount(1, "Old Oak Tree", 1, 5, 2));
        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        when(jdbc.query(sql.capture(), any(RowMapper.class), eq(1L))).thenReturn(fromDatabase);

        assertEquals(fromDatabase, repository.findScanCountsForTrail(1L));
        // COUNT(DISTINCT ...) is what stops repeat scans by the same user counting as extra users
        assertTrue(sql.getValue().contains("COUNT(DISTINCT s.scanned_by_user_id)"));
        assertTrue(sql.getValue().contains("WHERE tw.trail_id = ?"));
    }

    // ---------- Scan totals for every waymarker ----------

    @Test
    @SuppressWarnings("unchecked")
    void locationTotalsOnlyAskForThatLocation() {
        List<WaymarkerScanTotal> fromDatabase = List.of(new WaymarkerScanTotal(4, "Fern Grove", 0, 2, 1));
        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        when(jdbc.query(sql.capture(), any(RowMapper.class), eq(1L))).thenReturn(fromDatabase);

        assertEquals(fromDatabase, repository.findScanTotalsForLocation(1L));
        assertTrue(sql.getValue().contains("WHERE w.location_id = ?"));
        // Starting FROM waymarkers (not trail_waymarkers) is what includes waymarkers that are not on a trail
        assertTrue(sql.getValue().contains("FROM waymarkers w"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void allTotalsDoNotFilterByLocation() {
        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        when(jdbc.query(sql.capture(), any(RowMapper.class))).thenReturn(List.of());

        repository.findScanTotalsForAllWaymarkers();

        assertFalse(sql.getValue().contains("location_id = ?"));
    }
}
