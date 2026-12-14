package com.giftkeeper.domain;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Normalizes the common birthday formats returned by Android contact
 * providers into GiftKeeper's recurring MM-DD format.
 */
public final class ContactImportParser {
    private static final Pattern RECURRING_DATE =
            Pattern.compile("^(?:(\\d{4})[-/])?(\\d{1,2})[-/](\\d{1,2})(?:[T ].*)?$");

    private ContactImportParser() {}

    public static String normalizeBirthday(String raw) {
        if (raw == null) return "";
        String value = raw.trim();
        if (value.startsWith("--")) value = value.substring(2);
        Matcher match = RECURRING_DATE.matcher(value);
        if (!match.matches()) return "";

        try {
            int year = match.group(1) == null ? 2000 : Integer.parseInt(match.group(1));
            int month = Integer.parseInt(match.group(2));
            int day = Integer.parseInt(match.group(3));
            // A supplied year catches invalid dates; yearless birthdays use a
            // leap year so recurring February 29 remains valid.
            LocalDate.of(year, month, day);
            return String.format(java.util.Locale.ROOT, "%02d-%02d", month, day);
        } catch (DateTimeException | NumberFormatException invalid) {
            return "";
        }
    }
}
