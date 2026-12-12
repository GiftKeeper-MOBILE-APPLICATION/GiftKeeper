package com.giftkeeper.domain;

import java.time.LocalDate;

public final class Zodiac {
    private static final LocalDate LEAP_YEAR_START = LocalDate.of(2000, 1, 1);
    private static final int[] CUTOFFS = {20, 19, 21, 20, 21, 22, 23, 23, 23, 24, 23, 22};
    private static final String[] SIGNS = {"摩羯座", "水瓶座", "双鱼座", "白羊座", "金牛座", "双子座",
            "巨蟹座", "狮子座", "处女座", "天秤座", "天蝎座", "射手座"};

    private Zodiac() {}

    public static String fromBirthday(String birthday) {
        LocalDate date = ReminderManager.occurrence(birthday, true, LEAP_YEAR_START);
        if (date == null) return "";
        int month = date.getMonthValue();
        return SIGNS[(date.getDayOfMonth() >= CUTOFFS[month - 1] ? month : month - 1) % SIGNS.length];
    }
}
