package com.giftkeeper.domain;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.regex.Pattern;

public final class ReminderManager {
    private static final Pattern ANNUAL = Pattern.compile("[0-9]{2}-[0-9]{2}");
    private static final Pattern ONCE = Pattern.compile("[0-9]{4}-[0-9]{2}-[0-9]{2}");

    private ReminderManager() {}

    public static LocalDate occurrence(String value, boolean annual, LocalDate today) {
        if (value == null || !(annual ? ANNUAL : ONCE).matcher(value).matches()) return null;
        try {
            if (!annual) {
                LocalDate date = LocalDate.parse(value);
                return date.getYear() == 0 ? null : date;
            }
            MonthDay monthDay = MonthDay.parse("--" + value);
            LocalDate date = monthDay.atYear(today.getYear());
            return date.isBefore(today) ? monthDay.atYear(today.getYear() + 1) : date;
        } catch (DateTimeParseException invalid) {
            return null;
        }
    }

    public static boolean isValid(String value, boolean annual) {
        return occurrence(value, annual, LocalDate.of(2000, 1, 1)) != null;
    }

    public static long daysUntil(LocalDate today, LocalDate day) {
        return ChronoUnit.DAYS.between(today, day);
    }

    public static boolean upcoming(long days, int leadDays) { return days >= 0 && days <= leadDays; }

    public static boolean thisWeek(LocalDate today, LocalDate day) {
        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return !day.isBefore(monday) && day.isBefore(monday.plusWeeks(1));
    }

    public static String label(long days) {
        if (days < 0) return "已过期";
        if (days == 0) return "今天";
        if (days == 1) return "明天";
        return "还有 " + days + " 天";
    }

    public static Instant trigger(LocalDate day, int leadDays, ZoneId zone) {
        return day.minusDays(leadDays).atTime(9, 0).atZone(zone).toInstant();
    }

    public enum ListStatus { UPCOMING, OPEN, ARCHIVED }

    public static Comparator<ListKey> businessOrder(LocalDate today) {
        return Comparator.comparing((ListKey key) -> key.status)
                .thenComparing(Comparator.comparingInt((ListKey key) -> key.priority).reversed())
                .thenComparing(key -> key.date,
                        Comparator.nullsLast(Comparator.comparingLong(day -> Math.abs(daysUntil(today, day)))))
                .thenComparingLong(key -> key.id);
    }

    public static final class ListKey {
        public final ListStatus status;
        public final int priority;
        public final LocalDate date;
        public final long id;

        public ListKey(ListStatus status, int priority, LocalDate date, long id) {
            this.status = status;
            this.priority = priority;
            this.date = date;
            this.id = id;
        }
    }
}
