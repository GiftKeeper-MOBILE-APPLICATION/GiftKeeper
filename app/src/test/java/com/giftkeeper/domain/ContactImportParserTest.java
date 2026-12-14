package com.giftkeeper.domain;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class ContactImportParserTest {
    @Test public void normalizesFullAndRecurringDates() {
        assertEquals("05-12", ContactImportParser.normalizeBirthday("1998-05-12"));
        assertEquals("05-12", ContactImportParser.normalizeBirthday("--05-12"));
        assertEquals("02-29", ContactImportParser.normalizeBirthday("2000/02/29"));
        assertEquals("12-03", ContactImportParser.normalizeBirthday("1998-12-03T00:00:00"));
    }

    @Test public void rejectsMissingOrInvalidDates() {
        assertEquals("", ContactImportParser.normalizeBirthday(null));
        assertEquals("", ContactImportParser.normalizeBirthday(""));
        assertEquals("", ContactImportParser.normalizeBirthday("生日未知"));
        assertEquals("", ContactImportParser.normalizeBirthday("2001-02-29"));
        assertEquals("", ContactImportParser.normalizeBirthday("2020-13-01"));
    }
}
