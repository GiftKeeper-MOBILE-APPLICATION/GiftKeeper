package com.giftkeeper.domain;

import org.junit.Test;
import java.time.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static com.giftkeeper.domain.ReminderManager.*;
import static org.junit.Assert.*;

public class ReminderManagerTest {
    private final LocalDate yearEnd = LocalDate.of(2026, 12, 31);

    @Test public void dateInputIsStrictAndLeapDayIsAcceptedForAnnualDates() {
        assertFalse(isValid("", true));
        assertFalse(isValid("04-31", true));
        assertFalse(isValid("2026-02-29", false));
        assertFalse(isValid("2026-4-01", false));
        assertFalse(isValid("0000-01-01", false));
        assertFalse(isValid("01-01", false));
        assertTrue(isValid("02-29", true));
        assertTrue(isValid("2028-02-29", false));
    }

    @Test public void annualDatesRollOverAndKeepToday() {
        assertEquals(yearEnd, occurrence("12-31", true, yearEnd));
        assertEquals(LocalDate.of(2027, 1, 1), occurrence("01-01", true, yearEnd));
        assertEquals(LocalDate.of(2027, 12, 30), occurrence("12-30", true, yearEnd));
    }

    @Test public void leapDayFollowsTheOccurrenceYear() {
        assertEquals(LocalDate.of(2027, 2, 28), occurrence("02-29", true, yearEnd));
        assertEquals(LocalDate.of(2028, 2, 29), occurrence("02-29", true, LocalDate.of(2027, 3, 1)));
        assertEquals(LocalDate.of(2028, 2, 29), occurrence("02-29", true, LocalDate.of(2028, 2, 29)));
    }

    @Test public void oneTimeDatesCanExpire() {
        LocalDate event = occurrence("2026-12-30", false, yearEnd);
        assertEquals(-1, daysUntil(yearEnd, event));
        assertEquals("已过期", label(daysUntil(yearEnd, event)));
        assertFalse(upcoming(daysUntil(yearEnd, event), 7));
    }

    @Test public void thresholdIncludesItsEndpointsAcrossNewYear() {
        assertTrue(upcoming(0, 0));
        assertFalse(upcoming(1, 0));
        assertTrue(upcoming(daysUntil(yearEnd, occurrence("01-07", true, yearEnd)), 7));
        assertFalse(upcoming(daysUntil(yearEnd, occurrence("01-08", true, yearEnd)), 7));
        assertTrue(upcoming(30, 30));
        assertFalse(upcoming(31, 30));
    }

    @Test public void labelsAndNaturalWeekAreIndependentOfTheYear() {
        assertEquals("今天", label(0));
        assertEquals("明天", label(1));
        assertEquals("还有 7 天", label(7));
        assertTrue(thisWeek(yearEnd, LocalDate.of(2027, 1, 3)));
        assertFalse(thisWeek(yearEnd, LocalDate.of(2027, 1, 4)));
    }

    @Test public void triggerUsesNineInTheDeviceZoneOnTheTriggerDay() {
        LocalDate event = LocalDate.of(2027, 3, 16);
        assertEquals(Instant.parse("2027-03-13T14:00:00Z"), trigger(event, 3, ZoneId.of("America/New_York")));
        assertEquals(Instant.parse("2027-03-15T13:00:00Z"), trigger(event, 1, ZoneId.of("America/New_York")));
        assertEquals(Instant.parse("2027-03-15T01:00:00Z"), trigger(event, 1, ZoneId.of("Asia/Shanghai")));
    }

    @Test public void businessOrderUsesStatusThenPriorityThenDateWithMissingDatesLast() {
        List<ListKey> rows = new ArrayList<>(Arrays.asList(
                new ListKey(ListStatus.ARCHIVED, 3, yearEnd, 6),
                new ListKey(ListStatus.OPEN, 2, null, 5),
                new ListKey(ListStatus.OPEN, 3, yearEnd.plusDays(10), 2),
                new ListKey(ListStatus.UPCOMING, 1, yearEnd, 1),
                new ListKey(ListStatus.OPEN, 2, yearEnd.plusDays(2), 4),
                new ListKey(ListStatus.OPEN, 2, yearEnd.plusDays(1), 3)));
        rows.sort(businessOrder(yearEnd));
        assertArrayEquals(new long[]{1, 2, 3, 4, 5, 6}, rows.stream().mapToLong(row -> row.id).toArray());
    }
}
