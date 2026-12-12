package com.giftkeeper.domain;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class ZodiacTest {
    @Test public void determinesSignsFromTheBirthdayAndHandlesYearEnd() {
        assertEquals("摩羯座", Zodiac.fromBirthday("01-19"));
        assertEquals("水瓶座", Zodiac.fromBirthday("01-20"));
        assertEquals("双鱼座", Zodiac.fromBirthday("02-29"));
        assertEquals("双鱼座", Zodiac.fromBirthday("03-20"));
        assertEquals("白羊座", Zodiac.fromBirthday("03-21"));
        assertEquals("射手座", Zodiac.fromBirthday("12-21"));
        assertEquals("摩羯座", Zodiac.fromBirthday("12-22"));
    }

    @Test public void skipsMissingAndInvalidBirthdays() {
        assertEquals("", Zodiac.fromBirthday(""));
        assertEquals("", Zodiac.fromBirthday("04-31"));
        assertEquals("", Zodiac.fromBirthday("2026-04-15"));
    }
}
